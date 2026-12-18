// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.loot;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Random;
import org.bukkit.Keyed;

public interface LootTable extends Keyed
{
    @NotNull
    Collection<ItemStack> populateLoot(@Nullable final Random p0, @NotNull final LootContext p1);
    
    void fillInventory(@NotNull final Inventory p0, @Nullable final Random p1, @NotNull final LootContext p2);
}
