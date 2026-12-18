// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

public class GrassColor
{
    private static int[] pixels;
    
    public static void init(final int[] grassBuffer) {
        GrassColor.pixels = grassBuffer;
    }
    
    public static int get(final double temperature, final double downfall) {
        return ColorMapColorUtil.get(temperature, downfall, GrassColor.pixels, -65281);
    }
    
    public static int getDefaultColor() {
        return get(0.5, 1.0);
    }
    
    static {
        GrassColor.pixels = new int[65536];
    }
}
