// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import net.minecraft.util.StringRepresentable;

public enum DoorHingeSide implements StringRepresentable
{
    LEFT, 
    RIGHT;
    
    @Override
    public String toString() {
        return this.getSerializedName();
    }
    
    @Override
    public String getSerializedName() {
        return (this == DoorHingeSide.LEFT) ? "left" : "right";
    }
}
