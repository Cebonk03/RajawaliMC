// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;

public enum ItemRarity
{
    COMMON(NamedTextColor.WHITE), 
    UNCOMMON(NamedTextColor.YELLOW), 
    RARE(NamedTextColor.AQUA), 
    EPIC(NamedTextColor.LIGHT_PURPLE);
    
    private final NamedTextColor color;
    
    private ItemRarity(final NamedTextColor color) {
        this.color = color;
    }
    
    @NotNull
    public TextColor color() {
        return this.color;
    }
}
