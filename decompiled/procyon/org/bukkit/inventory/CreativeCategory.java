// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.translation.Translatable;

public enum CreativeCategory implements Translatable
{
    BUILDING_BLOCKS("buildingBlocks"), 
    DECORATIONS("decorations"), 
    REDSTONE("redstone"), 
    TRANSPORTATION("transportation"), 
    MISC("misc"), 
    FOOD("food"), 
    TOOLS("tools"), 
    COMBAT("combat"), 
    BREWING("brewing");
    
    private final String translationKey;
    
    private CreativeCategory(final String translationKey) {
        this.translationKey = "itemGroup." + translationKey;
    }
    
    @NotNull
    @Override
    public String translationKey() {
        return this.translationKey;
    }
}
