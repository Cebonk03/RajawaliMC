// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.loot;

import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import java.util.function.BiConsumer;

@FunctionalInterface
public interface LootTableSubProvider
{
    void generate(final BiConsumer<ResourceKey<LootTable>, LootTable.Builder> p0);
}
