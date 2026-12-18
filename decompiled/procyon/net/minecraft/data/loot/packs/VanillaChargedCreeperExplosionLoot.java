// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.loot.packs;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.Iterator;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.advancements.criterion.EntityTypePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import java.util.ArrayList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import java.util.function.BiConsumer;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;

record VanillaChargedCreeperExplosionLoot(HolderLookup.Provider registries) implements LootTableSubProvider {
    private static final List<Entry> ENTRIES;
    
    @Override
    public void generate(final BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        final HolderGetter<EntityType<?>> holderGetter = (HolderGetter<EntityType<?>>)this.registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENTITY_TYPE);
        final List<LootPoolEntryContainer.Builder<?>> list = new ArrayList<LootPoolEntryContainer.Builder<?>>(VanillaChargedCreeperExplosionLoot.ENTRIES.size());
        for (final Entry entry : VanillaChargedCreeperExplosionLoot.ENTRIES) {
            output.accept(entry.lootTable, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(entry.item))));
            final LootItemCondition.Builder builder = LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().entityType(EntityTypePredicate.of(holderGetter, entry.entityType)));
            list.add(NestedLootTable.lootTableReference(entry.lootTable).when(builder));
        }
        output.accept(BuiltInLootTables.CHARGED_CREEPER, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(AlternativesEntry.alternatives((LootPoolEntryContainer.Builder<?>[])list.toArray(LootPoolEntryContainer.Builder[]::new)))));
    }
    
    static {
        ENTRIES = List.of(new Entry(BuiltInLootTables.CHARGED_CREEPER_PIGLIN, EntityType.PIGLIN, Items.PIGLIN_HEAD), new Entry(BuiltInLootTables.CHARGED_CREEPER_CREEPER, EntityType.CREEPER, Items.CREEPER_HEAD), new Entry(BuiltInLootTables.CHARGED_CREEPER_SKELETON, EntityType.SKELETON, Items.SKELETON_SKULL), new Entry(BuiltInLootTables.CHARGED_CREEPER_WITHER_SKELETON, EntityType.WITHER_SKELETON, Items.WITHER_SKELETON_SKULL), new Entry(BuiltInLootTables.CHARGED_CREEPER_ZOMBIE, EntityType.ZOMBIE, Items.ZOMBIE_HEAD));
    }
    
    record Entry(ResourceKey<LootTable> lootTable, EntityType<?> entityType, Item item) {}
}
