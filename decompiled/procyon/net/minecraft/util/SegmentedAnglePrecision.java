// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.core.Direction;

public class SegmentedAnglePrecision
{
    private final int mask;
    private final int precision;
    private final float degreeToAngle;
    private final float angleToDegree;
    
    public SegmentedAnglePrecision(final int precision) {
        if (precision < 2) {
            throw new IllegalArgumentException("Precision cannot be less than 2 bits");
        }
        if (precision > 30) {
            throw new IllegalArgumentException("Precision cannot be greater than 30 bits");
        }
        final int i = 1 << precision;
        this.mask = i - 1;
        this.precision = precision;
        this.degreeToAngle = i / 360.0f;
        this.angleToDegree = 360.0f / i;
    }
    
    public boolean isSameAxis(final int first, final int second) {
        final int i = this.getMask() >> 1;
        return (first & i) == (second & i);
    }
    
    public int fromDirection(final Direction direction) {
        if (direction.getAxis().isVertical()) {
            return 0;
        }
        final int get2DDataValue = direction.get2DDataValue();
        return get2DDataValue << this.precision - 2;
    }
    
    public int fromDegreesWithTurns(final float degreesWithTurns) {
        return Math.round(degreesWithTurns * this.degreeToAngle);
    }
    
    public int fromDegrees(final float degrees) {
        return this.normalize(this.fromDegreesWithTurns(degrees));
    }
    
    public float toDegreesWithTurns(final int degrees) {
        return degrees * this.angleToDegree;
    }
    
    public float toDegrees(final int degreesWithTurns) {
        final float f = this.toDegreesWithTurns(this.normalize(degreesWithTurns));
        return (f >= 180.0f) ? (f - 360.0f) : f;
    }
    
    public int normalize(final int degrees) {
        return degrees & this.mask;
    }
    
    public int getMask() {
        return this.mask;
    }
}
