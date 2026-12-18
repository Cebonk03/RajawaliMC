/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import net.minecraft.world.level.ColorMapColorUtil;

public class FoliageColor {
    public static final int FOLIAGE_EVERGREEN = -10380959;
    public static final int FOLIAGE_BIRCH = -8345771;
    public static final int FOLIAGE_DEFAULT = -12012264;
    public static final int FOLIAGE_MANGROVE = -7158200;
    private static int[] pixels = new int[65536];
    private static transient /* synthetic */ String oSEWTkYqEX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void init(int[] foliageBuffer) {
        pixels = foliageBuffer;
    }

    public static int get(double temperature, double downfall) {
        return ColorMapColorUtil.get(temperature, downfall, pixels, -12012264);
    }
}

