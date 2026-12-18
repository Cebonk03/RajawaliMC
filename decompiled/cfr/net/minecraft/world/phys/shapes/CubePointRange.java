/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;

public class CubePointRange
extends AbstractDoubleList {
    private final int size;
    private final double scale;
    private static transient /* synthetic */ String CfFMlnhKsK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CubePointRange(int parts) {
        if (parts <= 0) {
            throw new IllegalArgumentException("Need at least 1 part");
        }
        this.size = parts + 1;
        this.scale = 1.0 / (double)parts;
    }

    @Override
    public double getDouble(int value) {
        return (double)value * this.scale;
    }

    @Override
    public int size() {
        return this.size;
    }
}

