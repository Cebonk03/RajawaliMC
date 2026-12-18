// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

public enum ClickType
{
    LEFT, 
    SHIFT_LEFT, 
    RIGHT, 
    SHIFT_RIGHT, 
    WINDOW_BORDER_LEFT, 
    WINDOW_BORDER_RIGHT, 
    MIDDLE, 
    NUMBER_KEY, 
    DOUBLE_CLICK, 
    DROP, 
    CONTROL_DROP, 
    CREATIVE, 
    SWAP_OFFHAND, 
    UNKNOWN;
    
    public boolean isKeyboardClick() {
        return this == ClickType.NUMBER_KEY || this == ClickType.DROP || this == ClickType.CONTROL_DROP || this == ClickType.SWAP_OFFHAND;
    }
    
    public boolean isMouseClick() {
        return this == ClickType.DOUBLE_CLICK || this == ClickType.LEFT || this == ClickType.RIGHT || this == ClickType.MIDDLE || this == ClickType.WINDOW_BORDER_LEFT || this == ClickType.SHIFT_LEFT || this == ClickType.SHIFT_RIGHT || this == ClickType.WINDOW_BORDER_RIGHT;
    }
    
    public boolean isCreativeAction() {
        return this == ClickType.MIDDLE || this == ClickType.CREATIVE;
    }
    
    public boolean isRightClick() {
        return this == ClickType.RIGHT || this == ClickType.SHIFT_RIGHT;
    }
    
    public boolean isLeftClick() {
        return this == ClickType.LEFT || this == ClickType.SHIFT_LEFT || this == ClickType.DOUBLE_CLICK || this == ClickType.CREATIVE;
    }
    
    public boolean isShiftClick() {
        return this == ClickType.SHIFT_LEFT || this == ClickType.SHIFT_RIGHT;
    }
}
