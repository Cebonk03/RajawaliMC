// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.loot.packs;

import java.util.List;
import net.minecraft.data.loot.LootTableSubProvider;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import java.util.Set;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;

public class TradeRebalanceLootTableProvider
{
    public static LootTableProvider create(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        return new LootTableProvider(output, Set.of(), List.of(new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)TradeRebalanceChestLoot::new, LootContextParamSets.CHEST)), registries);
    }
}
