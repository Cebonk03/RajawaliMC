// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.math;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Rotations
{
    public static final Rotations ZERO = ofDegrees(0.0, 0.0, 0.0);
    
    default Rotations ofDegrees(final double x, final double y, final double z) {
        return new RotationsImpl(x, y, z);
    }
    
    double x();
    
    double y();
    
    double z();
    
    Rotations withX(final double p0);
    
    Rotations withY(final double p0);
    
    Rotations withZ(final double p0);
    
    Rotations add(final double p0, final double p1, final double p2);
    
    default Rotations subtract(final double x, final double y, final double z) {
        return this.add(-x, -y, -z);
    }
}
