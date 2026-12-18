// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.math;

import org.joml.Vector3fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@FunctionalInterface
public interface Axis
{
    public static final Axis XN = angle -> new Quaternionf().rotationX(-angle);
    public static final Axis XP = angle -> new Quaternionf().rotationX(angle);
    public static final Axis YN = angle -> new Quaternionf().rotationY(-angle);
    public static final Axis YP = angle -> new Quaternionf().rotationY(angle);
    public static final Axis ZN = angle -> new Quaternionf().rotationZ(-angle);
    public static final Axis ZP = angle -> new Quaternionf().rotationZ(angle);
    
    default Axis of(final Vector3f axis) {
        return angle -> new Quaternionf().rotationAxis(angle, axis);
    }
    
    Quaternionf rotation(final float p0);
    
    default Quaternionf rotationDegrees(final float angle) {
        return this.rotation(angle * 0.017453292f);
    }
}
