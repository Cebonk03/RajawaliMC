/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util;

import org.jetbrains.annotations.NotNull;

public class EulerAngle {
    public static final EulerAngle ZERO = new EulerAngle(0.0, 0.0, 0.0);
    private final double x;
    private final double y;
    private final double z;
    private static transient /* synthetic */ String JCAiDAaAJt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EulerAngle(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    @NotNull
    public EulerAngle setX(double x) {
        return new EulerAngle(x, this.y, this.z);
    }

    @NotNull
    public EulerAngle setY(double y) {
        return new EulerAngle(this.x, y, this.z);
    }

    @NotNull
    public EulerAngle setZ(double z) {
        return new EulerAngle(this.x, this.y, z);
    }

    @NotNull
    public EulerAngle add(double x, double y, double z) {
        return new EulerAngle(this.x + x, this.y + y, this.z + z);
    }

    @NotNull
    public EulerAngle subtract(double x, double y, double z) {
        return this.add(-x, -y, -z);
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        EulerAngle that = (EulerAngle)o;
        return Double.compare(that.x, this.x) == 0 && Double.compare(that.y, this.y) == 0 && Double.compare(that.z, this.z) == 0;
    }

    public int hashCode() {
        long temp = Double.doubleToLongBits(this.x);
        int result = (int)(temp ^ temp >>> 32);
        temp = Double.doubleToLongBits(this.y);
        result = 31 * result + (int)(temp ^ temp >>> 32);
        temp = Double.doubleToLongBits(this.z);
        result = 31 * result + (int)(temp ^ temp >>> 32);
        return result;
    }
}

