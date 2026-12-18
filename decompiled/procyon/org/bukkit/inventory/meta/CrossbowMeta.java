// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import java.util.List;

public interface CrossbowMeta extends ItemMeta
{
    boolean hasChargedProjectiles();
    
    @NotNull
    List<ItemStack> getChargedProjectiles();
    
    void setChargedProjectiles(@Nullable final List<ItemStack> p0);
    
    void addChargedProjectile(@NotNull final ItemStack p0);
}
