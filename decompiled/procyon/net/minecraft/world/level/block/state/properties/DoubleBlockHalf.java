// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

public enum DoubleBlockHalf implements StringRepresentable
{
    UPPER(Direction.DOWN), 
    LOWER(Direction.UP);
    
    private final Direction directionToOther;
    
    private DoubleBlockHalf(final Direction directionToOther) {
        this.directionToOther = directionToOther;
    }
    
    public Direction getDirectionToOther() {
        return this.directionToOther;
    }
    
    @Override
    public String toString() {
        return this.getSerializedName();
    }
    
    @Override
    public String getSerializedName() {
        return (this == DoubleBlockHalf.UPPER) ? "upper" : "lower";
    }
    
    public DoubleBlockHalf getOtherHalf() {
        return (this == DoubleBlockHalf.UPPER) ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER;
    }
}
