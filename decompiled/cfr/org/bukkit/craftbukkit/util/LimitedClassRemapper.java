/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.MethodRemapper;
import org.objectweb.asm.commons.Remapper;

public class LimitedClassRemapper
extends ClassRemapper {
    private static transient /* synthetic */ String bETSRhHMwc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LimitedClassRemapper(ClassVisitor classVisitor, Remapper remapper) {
        super(classVisitor, remapper);
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        this.className = name;
        this.cv.visit(version, access, this.remapper.mapType(name), this.remapper.mapSignature(signature, false), superName, interfaces);
    }

    @Override
    protected MethodVisitor createMethodRemapper(MethodVisitor methodVisitor) {
        return new LimitedMethodRemapper(this, this.api, methodVisitor, this.remapper);
    }

    private class LimitedMethodRemapper
    extends MethodRemapper {
        private static transient /* synthetic */ String MwZGpxwiCm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        protected LimitedMethodRemapper(LimitedClassRemapper limitedClassRemapper, int api, MethodVisitor methodVisitor, Remapper remapper) {
            super(api, methodVisitor, remapper);
        }

        @Override
        public void visitMethodInsn(int opcodeAndSource, String owner, String name, String descriptor, boolean isInterface) {
            if (owner != null && owner.equals("java/lang/Enum") && name != null && name.equals("<init>")) {
                this.mv.visitMethodInsn(opcodeAndSource, owner, name, descriptor, isInterface);
                return;
            }
            super.visitMethodInsn(opcodeAndSource, owner, name, descriptor, isInterface);
        }
    }
}

