/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import net.minecraft.world.level.ColorMapColorUtil;

public class GrassColor {
    private static int[] pixels = new int[65536];
    private static transient /* synthetic */ String MJRUcwvZqW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void init(int[] grassBuffer) {
        pixels = grassBuffer;
    }

    public static int get(double temperature, double downfall) {
        return ColorMapColorUtil.get(temperature, downfall, pixels, -65281);
    }

    public static int getDefaultColor() {
        return GrassColor.get(0.5, 1.0);
    }
}

