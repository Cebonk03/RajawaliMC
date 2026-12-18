package io.papermc.asm.rules.method;

import io.papermc.asm.ClassProcessingContext;
import io.papermc.asm.rules.builder.matcher.TargetedMethodMatcher;
import io.papermc.asm.rules.generate.GeneratedMethodHolder;
import io.papermc.asm.rules.generate.GeneratedMethodHolder$MethodCallData;
import io.papermc.asm.rules.generate.GeneratedMethodHolder.ConstructorCallData;
import io.papermc.asm.util.DescriptorUtils;
import io.papermc.asm.util.OpcodeUtils;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;
import java.util.function.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

public interface StaticRewrite extends OwnableMethodRewriteRule.Filtered {
   String CONSTRUCTOR_METHOD_NAME = "<init>";
   String GENERATED_PREFIX = "paperAsmGenerated$";

   ClassDesc staticRedirectOwner(final ClassProcessingContext context);

   default MethodTypeDesc transformToRedirectDescriptor(final MethodTypeDesc intermediateDescriptor) {
      return intermediateDescriptor;
   }

   default MethodRewriteRule.Rewrite<GeneratedMethodHolder$MethodCallData> createRewrite(
      final ClassProcessingContext context, final MethodTypeDesc intermediateDescriptor, final GeneratedMethodHolder$MethodCallData originalCallData
   ) {
      return new MethodRewriteRule.RewriteSingle(
         OpcodeUtils.staticOp(originalCallData.isInvokeDynamic()),
         this.staticRedirectOwner(context),
         originalCallData.name(),
         this.transformToRedirectDescriptor(intermediateDescriptor),
         false,
         originalCallData.isInvokeDynamic()
      );
   }

   default MethodRewriteRule.Rewrite<ConstructorCallData> createConstructorRewrite(
      final ClassProcessingContext context, final MethodTypeDesc intermediateDescriptor, final ConstructorCallData originalCallData
   ) {
      String ownerString = DescriptorUtils.toOwner(originalCallData.owner());
      String staticMethodName = "create" + ownerString.substring(ownerString.lastIndexOf(47) + 1);
      return new StaticRewrite.RewriteConstructor(
         this.staticRedirectOwner(context),
         DescriptorUtils.toOwner(originalCallData.owner()),
         staticMethodName,
         this.transformToRedirectDescriptor(intermediateDescriptor)
      );
   }

   @Override
   default MethodRewriteRule.@Nullable Rewrite<?> rewrite(
      final ClassProcessingContext context,
      final boolean isInvokeDynamic,
      final int opcode,
      final ClassDesc owner,
      final String name,
      final MethodTypeDesc descriptor,
      final boolean isInterface
   ) {
      MethodTypeDesc modifiedDescriptor = descriptor;
      if (!OpcodeUtils.isVirtual(opcode, isInvokeDynamic) && !OpcodeUtils.isInterface(opcode, isInvokeDynamic)) {
         if (OpcodeUtils.isSpecial(opcode, isInvokeDynamic)) {
            if ("<init>".equals(name)) {
               modifiedDescriptor = modifiedDescriptor.changeReturnType(owner);
               return this.createConstructorRewrite(context, modifiedDescriptor, new ConstructorCallData(opcode, owner, descriptor));
            }

            throw new UnsupportedOperationException("Unhandled static rewrite: " + opcode + " " + owner + " " + name + " " + descriptor);
         }

         if (!OpcodeUtils.isStatic(opcode, isInvokeDynamic)) {
            throw new UnsupportedOperationException("Unhandled static rewrite: " + opcode + " " + owner + " " + name + " " + descriptor);
         }
      } else {
         modifiedDescriptor = modifiedDescriptor.insertParameterTypes(0, owner);
      }

      return this.createRewrite(context, modifiedDescriptor, new GeneratedMethodHolder$MethodCallData(opcode, owner, name, descriptor, isInvokeDynamic));
   }

   interface Generated extends StaticRewrite, GeneratedMethodHolder {
      ClassDesc existingType();

      TargetedMethodMatcher methodMatcher();

      @Override
      default ClassDesc staticRedirectOwner(final ClassProcessingContext context) {
         return DescriptorUtils.fromOwner(context.processingClassName());
      }

      @Override
      default MethodRewriteRule.Rewrite<GeneratedMethodHolder$MethodCallData> createRewrite(
         final ClassProcessingContext context, final MethodTypeDesc intermediateDescriptor, final GeneratedMethodHolder$MethodCallData originalCallData
      ) {
         return StaticRewrite.super.createRewrite(context, intermediateDescriptor, originalCallData)
            .withNamePrefix("paperAsmGenerated$")
            .withGeneratorInfo(this, originalCallData);
      }

      @Override
      default MethodRewriteRule.Rewrite<ConstructorCallData> createConstructorRewrite(
         final ClassProcessingContext context, final MethodTypeDesc intermediateDescriptor, final ConstructorCallData originalCallData
      ) {
         return StaticRewrite.super.createConstructorRewrite(context, intermediateDescriptor, originalCallData)
            .withNamePrefix("paperAsmGenerated$")
            .withGeneratorInfo(this, originalCallData);
      }

      interface Param extends StaticRewrite.Generated, io.papermc.asm.rules.generate.StaticRewriteGeneratedMethodHolder.Param {
         default MethodTypeDesc transformInvokedDescriptor(final MethodTypeDesc original, final Set<Integer> context) {
            return DescriptorUtils.replaceParameters(original, Predicate.isEqual(this.methodMatcher().targetType()), this.existingType(), context);
         }
      }

      interface Return extends StaticRewrite.Generated, io.papermc.asm.rules.generate.StaticRewriteGeneratedMethodHolder.Return {
         default MethodTypeDesc transformInvokedDescriptor(final MethodTypeDesc original, final Void context) {
            return original.changeReturnType(this.existingType());
         }
      }
   }

   record RewriteConstructor(
      ClassDesc staticRedirectOwner,
      String constructorOwner,
      String methodName,
      MethodTypeDesc descriptor,
      MethodRewriteRule.@Nullable GeneratorInfo<GeneratedMethodHolder.GeneratedMethodHolder> generatorInfo
   ) implements MethodRewriteRule.Rewrite<ConstructorCallData> {
      public RewriteConstructor(final ClassDesc staticRedirectOwner, final String constructorOwner, final String methodName, final MethodTypeDesc descriptor) {
         this(staticRedirectOwner, constructorOwner, methodName, descriptor, null);
      }

      @Override
      public void apply(final MethodVisitor delegate, final MethodNode context) {
         AbstractInsnNode insn = context.instructions.getLast();
         boolean lastInsnWasDup = false;
         boolean handled = false;
         Deque<String> typeStack = new ArrayDeque<>();

         while (insn != null) {
            if (insn.getOpcode() == 183 && "<init>".equals(((MethodInsnNode)insn).name)) {
               typeStack.push(((MethodInsnNode)insn).owner);
            }

            if (lastInsnWasDup && insn.getOpcode() == 187) {
               TypeInsnNode newNode = (TypeInsnNode)insn;
               if (typeStack.isEmpty()) {
                  if (!newNode.desc.equals(this.constructorOwner())) {
                     throw new IllegalStateException("typeStack was empty and the 'new' type didn't match the ctor type");
                  }

                  AbstractInsnNode dup = insn.getNext();
                  context.instructions.remove(insn);
                  context.instructions.remove(dup);
                  handled = true;
                  break;
               }

               String top = typeStack.pop();
               if (!newNode.desc.equals(top)) {
                  throw new IllegalStateException("typeStack top " + top + " didn't match expected " + newNode.desc + " from 'new' node");
               }
            }

            lastInsnWasDup = insn.getOpcode() == 89;
            insn = insn.getPrevious();
         }

         if (!handled) {
            throw new IllegalStateException("Didn't find new/dup before invokespecial for ctor");
         }

         delegate.visitMethodInsn(184, DescriptorUtils.toOwner(this.staticRedirectOwner()), this.methodName(), this.descriptor().descriptorString(), false);
      }

      @Override
      public void applyToBootstrapArguments(final Object[] arguments) {
         arguments[1] = new Handle(6, DescriptorUtils.toOwner(this.staticRedirectOwner()), this.methodName(), this.descriptor().descriptorString(), false);
         arguments[2] = Type.getMethodType(this.descriptor().descriptorString());
      }

      @Override
      public MethodRewriteRule.Rewrite<ConstructorCallData> withNamePrefix(final String prefix) {
         return new StaticRewrite.RewriteConstructor(
            this.staticRedirectOwner(), this.constructorOwner(), prefix + this.methodName(), this.descriptor(), this.generatorInfo()
         );
      }

      public MethodRewriteRule.Rewrite<ConstructorCallData> withGeneratorInfo(final GeneratedMethodHolder holder, final ConstructorCallData original) {
         return new StaticRewrite.RewriteConstructor(
            this.staticRedirectOwner(), this.constructorOwner(), this.methodName(), this.descriptor(), new MethodRewriteRule.GeneratorInfo<>(holder, original)
         );
      }

      @Override
      public MethodRewriteRule.@Nullable MethodGenerator createMethodGenerator() {
         if (this.generatorInfo == null) {
            return null;
         }

         ConstructorCallData original = this.generatorInfo.original();
         return factory -> this.generatorInfo
            .holder()
            .generateConstructor(
               factory, new GeneratedMethodHolder$MethodCallData(184, this.staticRedirectOwner(), this.methodName(), this.descriptor(), false), original
            );
      }
   }
}
