// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

public enum Action
{
    LEFT_CLICK_BLOCK, 
    RIGHT_CLICK_BLOCK, 
    LEFT_CLICK_AIR, 
    RIGHT_CLICK_AIR, 
    PHYSICAL;
    
    public boolean isLeftClick() {
        return this == Action.LEFT_CLICK_AIR || this == Action.LEFT_CLICK_BLOCK;
    }
    
    public boolean isRightClick() {
        return this == Action.RIGHT_CLICK_AIR || this == Action.RIGHT_CLICK_BLOCK;
    }
}
