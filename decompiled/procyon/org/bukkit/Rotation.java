// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.jetbrains.annotations.NotNull;

public enum Rotation
{
    NONE, 
    CLOCKWISE_45, 
    CLOCKWISE, 
    CLOCKWISE_135, 
    FLIPPED, 
    FLIPPED_45, 
    COUNTER_CLOCKWISE, 
    COUNTER_CLOCKWISE_45;
    
    private static final Rotation[] rotations;
    
    @NotNull
    public Rotation rotateClockwise() {
        return Rotation.rotations[this.ordinal() + 1 & 0x7];
    }
    
    @NotNull
    public Rotation rotateCounterClockwise() {
        return Rotation.rotations[this.ordinal() - 1 & 0x7];
    }
    
    static {
        rotations = values();
    }
}
