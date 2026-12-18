/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

final class DensityFunctions$Spline$$Lambda
implements CubicSpline.CoordinateVisitor {
    private final DensityFunction.Visitor arg$1;
    private static transient /* synthetic */ String KxLwbXotxf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DensityFunctions$Spline$$Lambda(DensityFunction.Visitor visitor) {
        this.arg$1 = visitor;
    }

    public Object visit(Object object) {
        return DensityFunctions.Spline.lambda$mapAll$0(this.arg$1, (DensityFunctions.Spline.Coordinate)object);
    }
}

