// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Color;

public interface LeatherArmorMeta extends ItemMeta
{
    @NotNull
    Color getColor();
    
    void setColor(@Nullable final Color p0);
    
    @NotNull
    LeatherArmorMeta clone();
    
    boolean isDyed();
}
