// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

public class DryFoliageColor
{
    public static final int FOLIAGE_DRY_DEFAULT = -10732494;
    private static int[] pixels;
    
    public static void init(final int[] pixels) {
        DryFoliageColor.pixels = pixels;
    }
    
    public static int get(final double x, final double y) {
        return ColorMapColorUtil.get(x, y, DryFoliageColor.pixels, -10732494);
    }
    
    static {
        DryFoliageColor.pixels = new int[65536];
    }
}
