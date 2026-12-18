// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

public class MemoryReserve
{
    private static byte[] reserve;
    
    public static void allocate() {
        MemoryReserve.reserve = new byte[10485760];
    }
    
    public static void release() {
        if (MemoryReserve.reserve != null) {
            MemoryReserve.reserve = null;
            try {
                System.gc();
                System.gc();
                System.gc();
            }
            catch (final Throwable t) {}
        }
    }
}
