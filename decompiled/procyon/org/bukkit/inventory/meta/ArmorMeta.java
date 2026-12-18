// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.meta.trim.ArmorTrim;

public interface ArmorMeta extends ItemMeta
{
    boolean hasTrim();
    
    void setTrim(@Nullable final ArmorTrim p0);
    
    @Nullable
    ArmorTrim getTrim();
    
    @NotNull
    ArmorMeta clone();
}
