// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.inventory;

import net.kyori.adventure.text.format.NamedTextColor;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.format.TextColor;

@Deprecated(forRemoval = true, since = "1.20.5")
public enum ItemRarity
{
    COMMON((TextColor)NamedTextColor.WHITE), 
    UNCOMMON((TextColor)NamedTextColor.YELLOW), 
    RARE((TextColor)NamedTextColor.AQUA), 
    EPIC((TextColor)NamedTextColor.LIGHT_PURPLE);
    
    TextColor color;
    
    private ItemRarity(final TextColor color) {
        this.color = color;
    }
    
    @NotNull
    public TextColor getColor() {
        return this.color;
    }
}
