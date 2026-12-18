// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;

public interface LootPoolEntry
{
    int getWeight(final float p0);
    
    void createItemStack(final Consumer<ItemStack> p0, final LootContext p1);
}
