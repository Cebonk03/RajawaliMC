/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.util;

public final class OpcodeUtils {
    private static transient /* synthetic */ String TaFzgcExyU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static boolean isVirtual(int opcode, boolean invokeDynamic) {
        return opcode == (invokeDynamic ? 5 : 182);
    }

    public static boolean isStatic(int opcode, boolean invokeDynamic) {
        return opcode == (invokeDynamic ? 6 : 184);
    }

    public static boolean isSpecial(int opcode, boolean invokeDynamic) {
        if (invokeDynamic) {
            return opcode == 7 || opcode == 8;
        }
        return opcode == 183;
    }

    public static boolean isInterface(int opcode, boolean invokeDynamic) {
        return opcode == (invokeDynamic ? 9 : 185);
    }

    public static int virtualOp(boolean invokeDynamic) {
        return invokeDynamic ? 5 : 182;
    }

    public static int staticOp(boolean invokeDynamic) {
        return invokeDynamic ? 6 : 184;
    }

    public static int interfaceOp(boolean invokeDynamic) {
        return invokeDynamic ? 9 : 185;
    }

    private OpcodeUtils() {
    }
}

