// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.loot.packs;

import java.util.List;
import net.minecraft.data.loot.LootTableSubProvider;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;

public class VanillaLootTableProvider
{
    public static LootTableProvider create(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        return new LootTableProvider(output, BuiltInLootTables.all(), List.of(new LootTableProvider.SubProviderEntry[] { new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaFishingLoot::new, LootContextParamSets.FISHING), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaChestLoot::new, LootContextParamSets.CHEST), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaEntityLoot::new, LootContextParamSets.ENTITY), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaEquipmentLoot::new, LootContextParamSets.EQUIPMENT), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaBlockLoot::new, LootContextParamSets.BLOCK), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaPiglinBarterLoot::new, LootContextParamSets.PIGLIN_BARTER), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaGiftLoot::new, LootContextParamSets.GIFT), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaArchaeologyLoot::new, LootContextParamSets.ARCHAEOLOGY), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaShearingLoot::new, LootContextParamSets.SHEARING), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaEntityInteractLoot::new, LootContextParamSets.ENTITY_INTERACT), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaBlockInteractLoot::new, LootContextParamSets.BLOCK_INTERACT), new LootTableProvider.SubProviderEntry((Function<HolderLookup.Provider, LootTableSubProvider>)VanillaChargedCreeperExplosionLoot::new, LootContextParamSets.ENTITY) }), registries);
    }
}
