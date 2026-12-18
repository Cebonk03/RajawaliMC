package io.papermc.asm.rules.method;

import io.papermc.asm.ClassProcessingContext;
import io.papermc.asm.rules.RewriteRule;
import io.papermc.asm.rules.generate.GeneratedMethodHolder;
import io.papermc.asm.rules.generate.GeneratedMethodHolder$CallData;
import io.papermc.asm.rules.generate.GeneratedMethodHolder$MethodCallData;
import io.papermc.asm.util.DescriptorUtils;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.commons.GeneratorAdapter;
import org.objectweb.asm.tree.MethodNode;

public interface MethodRewriteRule extends RewriteRule {
   String LAMBDA_METAFACTORY_OWNER = "java/lang/invoke/LambdaMetafactory";

   default boolean shouldProcess(
      final ClassProcessingContext context, final int opcode, final String owner, final String name, final String descriptor, final boolean isInterface
   ) {
      return true;
   }

   @Override
   default ClassVisitor createVisitor(final int api, final ClassVisitor parent, final ClassProcessingContext context) {
      record MethodKey(String owner, String name, MethodTypeDesc descriptor) {
      }

      final Map<MethodKey, MethodRewriteRule.MethodGenerator> methodsToGenerate = new LinkedHashMap<>();
      return new ClassVisitor(api, parent) {
         @Override
         public MethodVisitor visitMethod(final int access, final String name, final String descriptor, final String signature, final String[] exceptions) {
            final MethodVisitor methodVisitor = super.visitMethod(access, name, descriptor, signature, exceptions);
            final MethodNode mn = new MethodNode(this.api, access, name, descriptor, signature, exceptions);
            return new MethodVisitor(this.api, mn) {
               @Override
               public void visitMethodInsn(final int opcode, final String owner, final String namex, final String descriptorx, final boolean isInterface) {
                  if (MethodRewriteRule.this.shouldProcess(context, opcode, owner, namex, descriptorx, isInterface)) {
                     ClassDesc methodOwner = DescriptorUtils.fromOwner(owner);
                     MethodTypeDesc methodDesc = DescriptorUtils.methodDesc(descriptorx);
                     MethodRewriteRule.Rewrite<?> rewrite = MethodRewriteRule.this.rewrite(context, false, opcode, methodOwner, namex, methodDesc, isInterface);
                     if (rewrite != null) {
                        rewrite.apply(this.getDelegate(), mn);
                        MethodRewriteRule.MethodGenerator willGenerate = rewrite.createMethodGenerator();
                        if (willGenerate != null) {
                           methodsToGenerate.put(new MethodKey(owner, namex, methodDesc), willGenerate);
                        }

                        return;
                     }
                  }

                  super.visitMethodInsn(opcode, owner, namex, descriptorx, isInterface);
               }

               @Override
               public void visitInvokeDynamicInsn(
                  final String name, final String descriptorx, final Handle bootstrapMethodHandle, final Object... bootstrapMethodArguments
               ) {
                  if ("java/lang/invoke/LambdaMetafactory".equals(bootstrapMethodHandle.getOwner())
                     && bootstrapMethodArguments.length > 1
                     && bootstrapMethodArguments[1] instanceof Handle handle
                     && MethodRewriteRule.this.shouldProcess(
                        context, handle.getTag(), handle.getOwner(), handle.getName(), handle.getDesc(), handle.isInterface()
                     )) {
                     ClassDesc handleOwner = DescriptorUtils.fromOwner(handle.getOwner());
                     MethodTypeDesc handleDesc = DescriptorUtils.methodDesc(handle.getDesc());
                     MethodRewriteRule.Rewrite<?> rewrite = MethodRewriteRule.this.rewrite(
                        context, true, handle.getTag(), handleOwner, handle.getName(), handleDesc, handle.isInterface()
                     );
                     if (rewrite != null) {
                        rewrite.applyToBootstrapArguments(bootstrapMethodArguments);
                        MethodRewriteRule.MethodGenerator willGenerate = rewrite.createMethodGenerator();
                        if (willGenerate != null) {
                           methodsToGenerate.put(new MethodKey(handle.getOwner(), handle.getName(), handleDesc), willGenerate);
                        }
                     }
                  }

                  super.visitInvokeDynamicInsn(name, descriptorx, bootstrapMethodHandle, bootstrapMethodArguments);
               }

               @Override
               public void visitEnd() {
                  mn.accept(methodVisitor);
                  super.visitEnd();
               }
            };
         }

         @Override
         public void visitEnd() {
            RewriteRule.GeneratorAdapterFactory factory = (access, name, descriptor) -> {
               MethodVisitor methodVisitor = super.visitMethod(access, name, descriptor, null, null);
               return new GeneratorAdapter(methodVisitor, access, name, descriptor);
            };

            for (MethodRewriteRule.MethodGenerator consumer : methodsToGenerate.values()) {
               consumer.generate(factory);
            }

            super.visitEnd();
         }
      };
   }

   MethodRewriteRule.@Nullable Rewrite<?> rewrite(
      ClassProcessingContext context, boolean isInvokeDynamic, int opcode, ClassDesc owner, String name, MethodTypeDesc descriptor, boolean isInterface
   );

   record GeneratorInfo<D extends GeneratedMethodHolder$CallData>(GeneratedMethodHolder holder, D original) {
   }

   @FunctionalInterface
   interface MethodGenerator {
      void generate(RewriteRule.GeneratorAdapterFactory factory);
   }

   interface Rewrite<D extends GeneratedMethodHolder$CallData> {
      int BOOTSTRAP_HANDLE_IDX = 1;
      int DYNAMIC_TYPE_IDX = 2;

      void apply(MethodVisitor delegate, MethodNode context);

      void applyToBootstrapArguments(Object[] arguments);

      MethodRewriteRule.Rewrite<D> withGeneratorInfo(GeneratedMethodHolder holder, D original);

      MethodRewriteRule.Rewrite<D> withNamePrefix(String prefix);

      default MethodRewriteRule.Rewrite<D> withHandleExtras(final Consumer<Object[]> extras) {
         return this;
      }

      MethodRewriteRule.@Nullable MethodGenerator createMethodGenerator();
   }

   record RewriteSingle(
      int opcode,
      ClassDesc owner,
      String name,
      MethodTypeDesc descriptor,
      boolean isInterface,
      boolean isInvokeDynamic,
      MethodRewriteRule.@Nullable GeneratorInfo<GeneratedMethodHolder.GeneratedMethodHolder$MethodCallData> generatorInfo,
      @Nullable Consumer<Object[]> handleExtras
   ) implements MethodRewriteRule.Rewrite<GeneratedMethodHolder$MethodCallData> {
      public RewriteSingle(
         final int opcode, final ClassDesc owner, final String name, final MethodTypeDesc descriptor, final boolean isInterface, final boolean isInvokeDynamic
      ) {
         this(opcode, owner, name, descriptor, isInterface, isInvokeDynamic, null, null);
      }

      @Override
      public void apply(final MethodVisitor delegate, final MethodNode context) {
         delegate.visitMethodInsn(this.opcode(), DescriptorUtils.toOwner(this.owner()), this.name(), this.descriptor().descriptorString(), this.isInterface());
      }

      @Override
      public void applyToBootstrapArguments(final Object[] arguments) {
         arguments[1] = new Handle(this.opcode(), DescriptorUtils.toOwner(this.owner()), this.name(), this.descriptor().descriptorString(), this.isInterface());
         if (this.handleExtras != null) {
            this.handleExtras.accept(arguments);
         }
      }

      @Override
      public MethodRewriteRule.Rewrite<GeneratedMethodHolder$MethodCallData> withNamePrefix(final String prefix) {
         return new MethodRewriteRule.RewriteSingle(
            this.opcode(),
            this.owner(),
            prefix + this.name(),
            this.descriptor(),
            this.isInterface(),
            this.isInvokeDynamic(),
            this.generatorInfo(),
            this.handleExtras()
         );
      }

      public MethodRewriteRule.Rewrite<GeneratedMethodHolder$MethodCallData> withGeneratorInfo(
         final GeneratedMethodHolder holder, final GeneratedMethodHolder$MethodCallData original
      ) {
         return new MethodRewriteRule.RewriteSingle(
            this.opcode(),
            this.owner(),
            this.name(),
            this.descriptor(),
            this.isInterface(),
            this.isInvokeDynamic(),
            new MethodRewriteRule.GeneratorInfo<>(holder, original),
            this.handleExtras()
         );
      }

      @Override
      public MethodRewriteRule.Rewrite<GeneratedMethodHolder$MethodCallData> withHandleExtras(final Consumer<Object[]> extras) {
         return new MethodRewriteRule.RewriteSingle(
            this.opcode(), this.owner(), this.name(), this.descriptor(), this.isInterface(), this.isInvokeDynamic(), this.generatorInfo(), extras
         );
      }

      @Override
      public MethodRewriteRule.@Nullable MethodGenerator createMethodGenerator() {
         if (this.generatorInfo == null) {
            return null;
         }

         GeneratedMethodHolder$MethodCallData original = this.generatorInfo.original();
         return factory -> this.generatorInfo
            .holder()
            .generateMethod(
               factory, new GeneratedMethodHolder$MethodCallData(184, this.owner(), this.name(), this.descriptor(), this.isInvokeDynamic()), original
            );
      }
   }
}
