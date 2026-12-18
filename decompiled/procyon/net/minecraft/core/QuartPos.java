// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

public final class QuartPos
{
    public static final int BITS = 2;
    public static final int SIZE = 4;
    public static final int MASK = 3;
    private static final int SECTION_TO_QUARTS_BITS = 2;
    
    private QuartPos() {
    }
    
    public static int fromBlock(final int value) {
        return value >> 2;
    }
    
    public static int quartLocal(final int value) {
        return value & 0x3;
    }
    
    public static int toBlock(final int value) {
        return value << 2;
    }
    
    public static int fromSection(final int value) {
        return value << 2;
    }
    
    public static int toSection(final int value) {
        return value >> 2;
    }
}
