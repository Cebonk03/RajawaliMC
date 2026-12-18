// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

public final class MathUtil
{
    private MathUtil() {
    }
    
    public static long getCoordinateKey(final int x, final int z) {
        return (long)z << 32 | ((long)x & 0xFFFFFFFFL);
    }
}
