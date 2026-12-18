// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import org.objectweb.asm.commons.MethodRemapper;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.commons.ClassRemapper;

public class LimitedClassRemapper extends ClassRemapper
{
    public LimitedClassRemapper(final ClassVisitor classVisitor, final Remapper remapper) {
        super(classVisitor, remapper);
    }
    
    @Override
    public void visit(final int version, final int access, final String name, final String signature, final String superName, final String[] interfaces) {
        super.className = name;
        super.cv.visit(version, access, super.remapper.mapType(name), super.remapper.mapSignature(signature, false), superName, interfaces);
    }
    
    @Override
    protected MethodVisitor createMethodRemapper(final MethodVisitor methodVisitor) {
        return new LimitedMethodRemapper(super.api, methodVisitor, super.remapper);
    }
    
    private class LimitedMethodRemapper extends MethodRemapper
    {
        protected LimitedMethodRemapper(final LimitedClassRemapper limitedClassRemapper, final int api, final MethodVisitor methodVisitor, final Remapper remapper) {
            super(api, methodVisitor, remapper);
        }
        
        @Override
        public void visitMethodInsn(final int opcodeAndSource, final String owner, final String name, final String descriptor, final boolean isInterface) {
            if (owner != null && owner.equals("java/lang/Enum") && name != null && name.equals("<init>")) {
                super.mv.visitMethodInsn(opcodeAndSource, owner, name, descriptor, isInterface);
                return;
            }
            super.visitMethodInsn(opcodeAndSource, owner, name, descriptor, isInterface);
        }
    }
}
