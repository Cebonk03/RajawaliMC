/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

public final class QuartPos {
    public static final int BITS = 2;
    public static final int SIZE = 4;
    public static final int MASK = 3;
    private static final int SECTION_TO_QUARTS_BITS = 2;
    private static transient /* synthetic */ String TNbJTrGiJk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private QuartPos() {
    }

    public static int fromBlock(int value) {
        return value >> 2;
    }

    public static int quartLocal(int value) {
        return value & 3;
    }

    public static int toBlock(int value) {
        return value << 2;
    }

    public static int fromSection(int value) {
        return value << 2;
    }

    public static int toSection(int value) {
        return value >> 2;
    }
}

