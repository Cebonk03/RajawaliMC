// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.simd;

@Deprecated
public class SIMDDetection
{
    public static boolean isEnabled;
    public static boolean testRun;
    
    @Deprecated
    public static boolean canEnable() {
        try {
            return SIMDChecker.canEnable();
        }
        catch (final NoClassDefFoundError | Exception ignored) {
            return false;
        }
    }
    
    static {
        SIMDDetection.isEnabled = false;
        SIMDDetection.testRun = false;
    }
}
