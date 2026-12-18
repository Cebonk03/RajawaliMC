// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm.rules.method;

import java.util.function.Consumer;
import io.papermc.asm.rules.generate.GeneratedMethodHolder;
import java.util.Iterator;
import org.objectweb.asm.commons.GeneratorAdapter;
import org.objectweb.asm.Handle;
import java.lang.constant.MethodTypeDesc;
import java.lang.constant.ClassDesc;
import io.papermc.asm.util.DescriptorUtils;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.MethodVisitor;
import java.util.Map;
import java.util.LinkedHashMap;
import org.objectweb.asm.ClassVisitor;
import io.papermc.asm.ClassProcessingContext;
import io.papermc.asm.rules.RewriteRule;

public interface MethodRewriteRule extends RewriteRule
{
    public static final String LAMBDA_METAFACTORY_OWNER = "java/lang/invoke/LambdaMetafactory";
    
    default boolean shouldProcess(final ClassProcessingContext context, final int opcode, final String owner, final String name, final String descriptor, final boolean isInterface) {
        return true;
    }
    
    default ClassVisitor createVisitor(final int api, final ClassVisitor parent, final ClassProcessingContext context) {
        final Map<MethodRewriteRule.MethodKey, MethodRewriteRule.MethodGenerator> methodsToGenerate = new LinkedHashMap<MethodRewriteRule.MethodKey, MethodRewriteRule.MethodGenerator>();
        return new ClassVisitor(api, parent) {
            @Override
            public MethodVisitor visitMethod(final int access, final String name, final String descriptor, final String signature, final String[] exceptions) {
                final MethodVisitor methodVisitor = super.visitMethod(access, name, descriptor, signature, exceptions);
                final MethodNode mn = new MethodNode(this.api, access, name, descriptor, signature, exceptions);
                return new MethodVisitor(this.api, mn) {
                    @Override
                    public void visitMethodInsn(final int opcode, final String owner, final String name, final String descriptor, final boolean isInterface) {
                        if (MethodRewriteRule.this.shouldProcess(context, opcode, owner, name, descriptor, isInterface)) {
                            final ClassDesc methodOwner = DescriptorUtils.fromOwner(owner);
                            final MethodTypeDesc methodDesc = DescriptorUtils.methodDesc(descriptor);
                            final Rewrite<?> rewrite = MethodRewriteRule.this.rewrite(context, false, opcode, methodOwner, name, methodDesc, isInterface);
                            if (rewrite != null) {
                                rewrite.apply(this.getDelegate(), mn);
                                final MethodRewriteRule.MethodGenerator willGenerate = rewrite.createMethodGenerator();
                                if (willGenerate != null) {
                                    methodsToGenerate.put(new MethodRewriteRule.MethodKey(owner, name, methodDesc), willGenerate);
                                }
                                return;
                            }
                        }
                        super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
                    }
                    
                    @Override
                    public void visitInvokeDynamicInsn(final String name, final String descriptor, final Handle bootstrapMethodHandle, final Object... bootstrapMethodArguments) {
                        if ("java/lang/invoke/LambdaMetafactory".equals(bootstrapMethodHandle.getOwner()) && bootstrapMethodArguments.length > 1) {
                            final Object o = bootstrapMethodArguments[1];
                            if (o instanceof final Handle handle) {
                                if (MethodRewriteRule.this.shouldProcess(context, handle.getTag(), handle.getOwner(), handle.getName(), handle.getDesc(), handle.isInterface())) {
                                    final ClassDesc handleOwner = DescriptorUtils.fromOwner(handle.getOwner());
                                    final MethodTypeDesc handleDesc = DescriptorUtils.methodDesc(handle.getDesc());
                                    final Rewrite<?> rewrite = MethodRewriteRule.this.rewrite(context, true, handle.getTag(), handleOwner, handle.getName(), handleDesc, handle.isInterface());
                                    if (rewrite != null) {
                                        rewrite.applyToBootstrapArguments(bootstrapMethodArguments);
                                        final MethodRewriteRule.MethodGenerator willGenerate = rewrite.createMethodGenerator();
                                        if (willGenerate != null) {
                                            methodsToGenerate.put(new MethodRewriteRule.MethodKey(handle.getOwner(), handle.getName(), handleDesc), willGenerate);
                                        }
                                    }
                                }
                            }
                        }
                        super.visitInvokeDynamicInsn(name, descriptor, bootstrapMethodHandle, bootstrapMethodArguments);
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
                final GeneratorAdapterFactory factory = (access, name, descriptor) -> {
                    final MethodVisitor methodVisitor = super.visitMethod(access, name, descriptor, null, null);
                    return new GeneratorAdapter(methodVisitor, access, name, descriptor);
                };
                for (final MethodRewriteRule.MethodGenerator consumer : methodsToGenerate.values()) {
                    consumer.generate(factory);
                }
                super.visitEnd();
            }
        };
    }
    
    Rewrite<?> rewrite(final ClassProcessingContext context, final boolean isInvokeDynamic, final int opcode, final ClassDesc owner, final String name, final MethodTypeDesc descriptor, final boolean isInterface);
    
    public interface Rewrite<D extends GeneratedMethodHolder.CallData>
    {
        public static final int BOOTSTRAP_HANDLE_IDX = 1;
        public static final int DYNAMIC_TYPE_IDX = 2;
        
        void apply(final MethodVisitor delegate, final MethodNode context);
        
        void applyToBootstrapArguments(final Object[] arguments);
        
        Rewrite<D> withGeneratorInfo(final GeneratedMethodHolder holder, final D original);
        
        Rewrite<D> withNamePrefix(final String prefix);
        
        default Rewrite<D> withHandleExtras(final Consumer<Object[]> extras) {
            return this;
        }
        
        MethodRewriteRule.MethodGenerator createMethodGenerator();
    }
    
    record RewriteSingle(int opcode, ClassDesc owner, String name, MethodTypeDesc descriptor, boolean isInterface, boolean isInvokeDynamic, MethodRewriteRule.GeneratorInfo<GeneratedMethodHolder.MethodCallData> generatorInfo, Consumer<Object[]> handleExtras) implements Rewrite<GeneratedMethodHolder.MethodCallData> {
        public RewriteSingle(final int opcode, final ClassDesc owner, final String name, final MethodTypeDesc descriptor, final boolean isInterface, final boolean isInvokeDynamic) {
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
        public Rewrite<GeneratedMethodHolder.MethodCallData> withNamePrefix(final String prefix) {
            return new RewriteSingle(this.opcode(), this.owner(), prefix + this.name(), this.descriptor(), this.isInterface(), this.isInvokeDynamic(), this.generatorInfo(), this.handleExtras());
        }
        
        @Override
        public Rewrite<GeneratedMethodHolder.MethodCallData> withGeneratorInfo(final GeneratedMethodHolder holder, final GeneratedMethodHolder.MethodCallData original) {
            return new RewriteSingle(this.opcode(), this.owner(), this.name(), this.descriptor(), this.isInterface(), this.isInvokeDynamic(), (MethodRewriteRule.GeneratorInfo<GeneratedMethodHolder.MethodCallData>)new MethodRewriteRule.GeneratorInfo(holder, (GeneratedMethodHolder.CallData)original), this.handleExtras());
        }
        
        @Override
        public Rewrite<GeneratedMethodHolder.MethodCallData> withHandleExtras(final Consumer<Object[]> extras) {
            return new RewriteSingle(this.opcode(), this.owner(), this.name(), this.descriptor(), this.isInterface(), this.isInvokeDynamic(), this.generatorInfo(), extras);
        }
        
        @Override
        public MethodRewriteRule.MethodGenerator createMethodGenerator() {
            if (this.generatorInfo == null) {
                return null;
            }
            final GeneratedMethodHolder.MethodCallData original = (GeneratedMethodHolder.MethodCallData)this.generatorInfo.original();
            return factory -> this.generatorInfo.holder().generateMethod(factory, new GeneratedMethodHolder.MethodCallData(184, this.owner(), this.name(), this.descriptor(), this.isInvokeDynamic()), original);
        }
    }
}
