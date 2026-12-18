/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.phys.shapes;

import java.util.List;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.VoxelShape;

final class VoxelShape$$Lambda
implements DiscreteVoxelShape.IntLineConsumer {
    private final List arg$1;
    private final double[] arg$2;
    private final double arg$3;
    private final double[] arg$4;
    private final double arg$5;
    private final double[] arg$6;
    private final double arg$7;
    private static transient /* synthetic */ String oZBBqzmBlO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VoxelShape$$Lambda(List list, double[] dArray, double d, double[] dArray2, double d2, double[] dArray3, double d3) {
        this.arg$1 = list;
        this.arg$2 = dArray;
        this.arg$3 = d;
        this.arg$4 = dArray2;
        this.arg$5 = d2;
        this.arg$6 = dArray3;
        this.arg$7 = d3;
    }

    @Override
    public void consume(int n, int n2, int n3, int n4, int n5, int n6) {
        VoxelShape.lambda$toAabbsUncached$0(this.arg$1, this.arg$2, this.arg$3, this.arg$4, this.arg$5, this.arg$6, this.arg$7, n, n2, n3, n4, n5, n6);
    }
}

