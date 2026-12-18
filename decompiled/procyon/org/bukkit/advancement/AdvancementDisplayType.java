// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.advancement;

import org.jetbrains.annotations.NotNull;
import org.bukkit.ChatColor;

@Deprecated(forRemoval = true)
public enum AdvancementDisplayType
{
    TASK(ChatColor.GREEN), 
    CHALLENGE(ChatColor.DARK_PURPLE), 
    GOAL(ChatColor.GREEN);
    
    private final ChatColor color;
    
    private AdvancementDisplayType(final ChatColor color) {
        this.color = color;
    }
    
    @NotNull
    public ChatColor getColor() {
        return this.color;
    }
}
