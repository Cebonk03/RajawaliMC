/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleArrays;

public final class OffsetDoubleList
extends AbstractDoubleList {
    public final double[] src;
    public final int size;
    public final double offset;
    private static transient /* synthetic */ String WQiVDHLuqJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public OffsetDoubleList(double[] src, double offset) {
        this.src = src;
        this.offset = offset;
        this.size = src.length;
    }

    public OffsetDoubleList(double[] src, double offset, int size) {
        this.src = src;
        this.offset = offset;
        this.size = size;
    }

    @Override
    public double getDouble(int value) {
        return this.src[value] + this.offset;
    }

    @Override
    public int size() {
        return this.size;
    }

    public double[] extractRawArray() {
        int expected = this.size;
        if (expected == 0) {
            return DoubleArrays.EMPTY_ARRAY;
        }
        double[] raw = this.src;
        if (raw.length == expected) {
            return raw;
        }
        double[] copy = new double[expected];
        System.arraycopy(raw, 0, copy, 0, expected);
        return copy;
    }
}

