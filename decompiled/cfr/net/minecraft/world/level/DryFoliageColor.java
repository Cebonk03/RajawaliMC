/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import net.minecraft.world.level.ColorMapColorUtil;

public class DryFoliageColor {
    public static final int FOLIAGE_DRY_DEFAULT = -10732494;
    private static int[] pixels = new int[65536];
    private static transient /* synthetic */ String xVOKoXiwwD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void init(int[] pixels) {
        DryFoliageColor.pixels = pixels;
    }

    public static int get(double x, double y) {
        return ColorMapColorUtil.get(x, y, pixels, -10732494);
    }
}

