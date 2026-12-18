package org.bukkit.craftbukkit.util;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.MethodRemapper;
import org.objectweb.asm.commons.Remapper;

public class LimitedClassRemapper extends ClassRemapper {
   public LimitedClassRemapper(ClassVisitor classVisitor, Remapper remapper) {
      super(classVisitor, remapper);
   }

   @Override
   public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
      super.className = name;
      super.cv.visit(version, access, super.remapper.mapType(name), super.remapper.mapSignature(signature, false), superName, interfaces);
   }

   @Override
   protected MethodVisitor createMethodRemapper(MethodVisitor methodVisitor) {
      return new LimitedClassRemapper.LimitedMethodRemapper(super.api, methodVisitor, super.remapper);
   }

   private class LimitedMethodRemapper extends MethodRemapper {
      protected LimitedMethodRemapper(int api, MethodVisitor methodVisitor, Remapper remapper) {
         super(api, methodVisitor, remapper);
      }

      @Override
      public void visitMethodInsn(int opcodeAndSource, String owner, String name, String descriptor, boolean isInterface) {
         if (owner != null && owner.equals("java/lang/Enum") && name != null && name.equals("<init>")) {
            super.mv.visitMethodInsn(opcodeAndSource, owner, name, descriptor, isInterface);
         } else {
            super.visitMethodInsn(opcodeAndSource, owner, name, descriptor, isInterface);
         }
      }
   }
}
