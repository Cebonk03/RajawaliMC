/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import net.minecraft.core.Direction;

public class SegmentedAnglePrecision {
    private final int mask;
    private final int precision;
    private final float degreeToAngle;
    private final float angleToDegree;
    private static transient /* synthetic */ String pNaTwtrJmt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SegmentedAnglePrecision(int precision) {
        if (precision < 2) {
            throw new IllegalArgumentException("Precision cannot be less than 2 bits");
        }
        if (precision > 30) {
            throw new IllegalArgumentException("Precision cannot be greater than 30 bits");
        }
        int i = 1 << precision;
        this.mask = i - 1;
        this.precision = precision;
        this.degreeToAngle = (float)i / 360.0f;
        this.angleToDegree = 360.0f / (float)i;
    }

    public boolean isSameAxis(int first, int second) {
        int i = this.getMask() >> 1;
        return (first & i) == (second & i);
    }

    public int fromDirection(Direction direction) {
        if (direction.getAxis().isVertical()) {
            return 0;
        }
        int get2DDataValue = direction.get2DDataValue();
        return get2DDataValue << this.precision - 2;
    }

    public int fromDegreesWithTurns(float degreesWithTurns) {
        return Math.round(degreesWithTurns * this.degreeToAngle);
    }

    public int fromDegrees(float degrees) {
        return this.normalize(this.fromDegreesWithTurns(degrees));
    }

    public float toDegreesWithTurns(int degrees) {
        return (float)degrees * this.angleToDegree;
    }

    public float toDegrees(int degreesWithTurns) {
        float f = this.toDegreesWithTurns(this.normalize(degreesWithTurns));
        return f >= 180.0f ? f - 360.0f : f;
    }

    public int normalize(int degrees) {
        return degrees & this.mask;
    }

    public int getMask() {
        return this.mask;
    }
}

