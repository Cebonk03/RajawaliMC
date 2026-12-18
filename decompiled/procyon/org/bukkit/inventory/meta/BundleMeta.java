// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import java.util.List;

public interface BundleMeta extends ItemMeta
{
    boolean hasItems();
    
    @NotNull
    List<ItemStack> getItems();
    
    void setItems(@Nullable final List<ItemStack> p0);
    
    void addItem(@NotNull final ItemStack p0);
}
