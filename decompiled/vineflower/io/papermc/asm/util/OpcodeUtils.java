package io.papermc.asm.util;

public final class OpcodeUtils {
   public static boolean isVirtual(final int opcode, final boolean invokeDynamic) {
      return opcode == (invokeDynamic ? 5 : 182);
   }

   public static boolean isStatic(final int opcode, final boolean invokeDynamic) {
      return opcode == (invokeDynamic ? 6 : 184);
   }

   public static boolean isSpecial(final int opcode, final boolean invokeDynamic) {
      return !invokeDynamic ? opcode == 183 : opcode == 7 || opcode == 8;
   }

   public static boolean isInterface(final int opcode, final boolean invokeDynamic) {
      return opcode == (invokeDynamic ? 9 : 185);
   }

   public static int virtualOp(final boolean invokeDynamic) {
      return invokeDynamic ? 5 : 182;
   }

   public static int staticOp(final boolean invokeDynamic) {
      return invokeDynamic ? 6 : 184;
   }

   public static int interfaceOp(final boolean invokeDynamic) {
      return invokeDynamic ? 9 : 185;
   }

   private OpcodeUtils() {
   }
}
