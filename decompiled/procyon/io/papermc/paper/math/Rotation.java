// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.math;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Rotation
{
    default Rotation rotation(final float yaw, final float pitch) {
        return new RotationImpl(yaw, pitch);
    }
    
    float pitch();
    
    float yaw();
}
