/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.math;

import io.papermc.paper.math.RotationsImpl;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Rotations {
    public static final Rotations ZERO = Rotations.ofDegrees(0.0, 0.0, 0.0);

    public static Rotations ofDegrees(double x, double y, double z) {
        return new RotationsImpl(x, y, z);
    }

    public double x();

    public double y();

    public double z();

    public Rotations withX(double var1);

    public Rotations withY(double var1);

    public Rotations withZ(double var1);

    public Rotations add(double var1, double var3, double var5);

    default public Rotations subtract(double x, double y, double z) {
        return this.add(-x, -y, -z);
    }
}

