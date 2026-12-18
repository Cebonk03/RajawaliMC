/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

public interface ColorMapColorUtil {
    public static int get(double x, double y, int[] pixels, int defaultValue) {
        int i1 = (int)((1.0 - (y *= x)) * 255.0);
        int i = (int)((1.0 - x) * 255.0);
        int i2 = i1 << 8 | i;
        return i2 >= pixels.length ? defaultValue : pixels[i2];
    }
}

