// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

public class FoliageColor
{
    public static final int FOLIAGE_EVERGREEN = -10380959;
    public static final int FOLIAGE_BIRCH = -8345771;
    public static final int FOLIAGE_DEFAULT = -12012264;
    public static final int FOLIAGE_MANGROVE = -7158200;
    private static int[] pixels;
    
    public static void init(final int[] foliageBuffer) {
        FoliageColor.pixels = foliageBuffer;
    }
    
    public static int get(final double temperature, final double downfall) {
        return ColorMapColorUtil.get(temperature, downfall, FoliageColor.pixels, -12012264);
    }
    
    static {
        FoliageColor.pixels = new int[65536];
    }
}
