// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

public interface ColorMapColorUtil
{
    default int get(final double x, double y, final int[] pixels, final int defaultValue) {
        y *= x;
        final int i = (int)((1.0 - x) * 255.0);
        final int i2 = (int)((1.0 - y) * 255.0);
        final int i3 = i2 << 8 | i;
        return (i3 >= pixels.length) ? defaultValue : pixels[i3];
    }
}
