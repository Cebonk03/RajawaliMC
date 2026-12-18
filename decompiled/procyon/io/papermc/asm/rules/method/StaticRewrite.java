// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm.rules.method;

import io.papermc.asm.util.DescriptorUtils;
import io.papermc.asm.util.OpcodeUtils;
import io.papermc.asm.rules.generate.GeneratedMethodHolder;
import java.lang.constant.MethodTypeDesc;
import java.lang.constant.ClassDesc;
import io.papermc.asm.ClassProcessingContext;

public interface StaticRewrite extends OwnableMethodRewriteRule.Filtered
{
    public static final String CONSTRUCTOR_METHOD_NAME = "<init>";
    public static final String GENERATED_PREFIX = "paperAsmGenerated$";
    
    ClassDesc staticRedirectOwner(final ClassProcessingContext context);
    
    default MethodTypeDesc transformToRedirectDescriptor(final MethodTypeDesc intermediateDescriptor) {
        return intermediateDescriptor;
    }
    
    default MethodRewriteRule.Rewrite<GeneratedMethodHolder.MethodCallData> createRewrite(final ClassProcessingContext context, final MethodTypeDesc intermediateDescriptor, final GeneratedMethodHolder.MethodCallData originalCallData) {
        return new MethodRewriteRule.RewriteSingle(OpcodeUtils.staticOp(originalCallData.isInvokeDynamic()), this.staticRedirectOwner(context), originalCallData.name(), this.transformToRedirectDescriptor(intermediateDescriptor), false, originalCallData.isInvokeDynamic());
    }
    
    default MethodRewriteRule.Rewrite<GeneratedMethodHolder.ConstructorCallData> createConstructorRewrite(final ClassProcessingContext context, final MethodTypeDesc intermediateDescriptor, final GeneratedMethodHolder.ConstructorCallData originalCallData) {
        final String ownerString = DescriptorUtils.toOwner(originalCallData.owner());
        final String staticMethodName = "create" + ownerString.substring(ownerString.lastIndexOf(47) + 1);
        return (MethodRewriteRule.Rewrite<GeneratedMethodHolder.ConstructorCallData>)new StaticRewrite.RewriteConstructor(this.staticRedirectOwner(context), DescriptorUtils.toOwner(originalCallData.owner()), staticMethodName, this.transformToRedirectDescriptor(intermediateDescriptor));
    }
    
    default MethodRewriteRule.Rewrite<?> rewrite(final ClassProcessingContext context, final boolean isInvokeDynamic, final int opcode, final ClassDesc owner, final String name, final MethodTypeDesc descriptor, final boolean isInterface) {
        MethodTypeDesc modifiedDescriptor = descriptor;
        if (OpcodeUtils.isVirtual(opcode, isInvokeDynamic) || OpcodeUtils.isInterface(opcode, isInvokeDynamic)) {
            modifiedDescriptor = modifiedDescriptor.insertParameterTypes(0, new ClassDesc[] { owner });
        }
        else if (OpcodeUtils.isSpecial(opcode, isInvokeDynamic)) {
            if ("<init>".equals(name)) {
                modifiedDescriptor = modifiedDescriptor.changeReturnType(owner);
                return this.createConstructorRewrite(context, modifiedDescriptor, new GeneratedMethodHolder.ConstructorCallData(opcode, owner, descriptor));
            }
            throw new UnsupportedOperationException("Unhandled static rewrite: " + opcode + " " + owner + " " + name + " " + descriptor);
        }
        else if (!OpcodeUtils.isStatic(opcode, isInvokeDynamic)) {
            throw new UnsupportedOperationException("Unhandled static rewrite: " + opcode + " " + owner + " " + name + " " + descriptor);
        }
        return this.createRewrite(context, modifiedDescriptor, new GeneratedMethodHolder.MethodCallData(opcode, owner, name, descriptor, isInvokeDynamic));
    }
}
