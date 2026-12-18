/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.math;

import io.papermc.paper.math.Rotations;
import org.jspecify.annotations.NullMarked;

@NullMarked
record RotationsImpl(double x, double y, double z) implements Rotations
{
    private static transient /* synthetic */ String krOjpQrJDk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public RotationsImpl withX(double x) {
        return new RotationsImpl(x, this.y, this.z);
    }

    @Override
    public RotationsImpl withY(double y) {
        return new RotationsImpl(this.x, y, this.z);
    }

    @Override
    public RotationsImpl withZ(double z) {
        return new RotationsImpl(this.x, this.y, z);
    }

    @Override
    public RotationsImpl add(double x, double y, double z) {
        return new RotationsImpl(this.x + x, this.y + y, this.z + z);
    }
}

