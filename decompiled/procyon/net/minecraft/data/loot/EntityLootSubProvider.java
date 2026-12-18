// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.loot;

import java.util.HashMap;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.frog.FrogVariant;
import net.minecraft.world.level.storage.loot.predicates.DamageSourceCondition;
import net.minecraft.advancements.criterion.DamageSourcePredicate;
import net.minecraft.core.HolderGetter;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.HashSet;
import java.util.function.BiConsumer;
import java.util.Iterator;
import net.minecraft.advancements.criterion.EntitySubPredicate;
import net.minecraft.advancements.criterion.SheepPredicate;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.item.DyeColor;
import com.google.common.collect.Maps;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import java.util.List;
import net.minecraft.core.HolderSet;
import net.minecraft.advancements.criterion.EnchantmentPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.EntityEquipmentPredicate;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.advancements.criterion.EntityFlagsPredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import java.util.Map;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.HolderLookup;

public abstract class EntityLootSubProvider implements LootTableSubProvider
{
    protected final HolderLookup.Provider registries;
    private final FeatureFlagSet allowed;
    private final FeatureFlagSet required;
    private final Map<EntityType<?>, Map<ResourceKey<LootTable>, LootTable.Builder>> map;
    
    protected final AnyOfCondition.Builder shouldSmeltLoot() {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return AnyOfCondition.anyOf(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().flags(EntityFlagsPredicate.Builder.flags().setOnFire(true))), LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity().equipment(EntityEquipmentPredicate.Builder.equipment().mainhand(ItemPredicate.Builder.item().withComponents(DataComponentMatchers.Builder.components().partial(DataComponentPredicates.ENCHANTMENTS, EnchantmentsPredicate.enchantments(List.of(new EnchantmentPredicate(registryLookup.getOrThrow(EnchantmentTags.SMELTS_LOOT), MinMaxBounds.Ints.ANY)))).build())))));
    }
    
    protected EntityLootSubProvider(final FeatureFlagSet required, final HolderLookup.Provider registries) {
        this(required, required, registries);
    }
    
    protected EntityLootSubProvider(final FeatureFlagSet allowed, final FeatureFlagSet required, final HolderLookup.Provider registries) {
        this.map = (Map<EntityType<?>, Map<ResourceKey<LootTable>, LootTable.Builder>>)Maps.newHashMap();
        this.allowed = allowed;
        this.required = required;
        this.registries = registries;
    }
    
    public static LootPool.Builder createSheepDispatchPool(final Map<DyeColor, ResourceKey<LootTable>> lootTables) {
        AlternativesEntry.Builder builder = AlternativesEntry.alternatives((LootPoolEntryContainer.Builder<?>[])new LootPoolEntryContainer.Builder[0]);
        for (final Map.Entry<DyeColor, ResourceKey<LootTable>> entry : lootTables.entrySet()) {
            builder = builder.otherwise(NestedLootTable.lootTableReference(entry.getValue()).when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().components(DataComponentMatchers.Builder.components().exact(DataComponentExactPredicate.expect(DataComponents.SHEEP_COLOR, entry.getKey())).build()).subPredicate(SheepPredicate.hasWool()))));
        }
        return LootPool.lootPool().add(builder);
    }
    
    public abstract void generate();
    
    @Override
    public void generate(final BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        this.generate();
        final Set<ResourceKey<LootTable>> set = new HashSet<ResourceKey<LootTable>>();
        BuiltInRegistries.ENTITY_TYPE.listElements().forEach(reference -> {
            final EntityType<?> entityType = reference.value();
            if (entityType.isEnabled(this.allowed)) {
                final Optional<ResourceKey<LootTable>> defaultLootTable = entityType.getDefaultLootTable();
                if (defaultLootTable.isPresent()) {
                    final Map<ResourceKey<LootTable>, LootTable.Builder> map = this.map.remove(entityType);
                    if (entityType.isEnabled(this.required) && (map == null || !map.containsKey(defaultLootTable.get()))) {
                        new IllegalStateException(String.format(Locale.ROOT, "Missing loottable '%s' for '%s'", defaultLootTable.get(), reference.key().identifier()));
                        throw;
                    }
                    else if (map != null) {
                        map.forEach((resourceKey, builder) -> {
                            if (!set.add(resourceKey)) {
                                new IllegalStateException(String.format(Locale.ROOT, "Duplicate loottable '%s' for '%s'", resourceKey, reference.key().identifier()));
                                throw;
                            }
                            else {
                                output.accept(resourceKey, builder);
                            }
                        });
                    }
                }
                else {
                    final Map<ResourceKey<LootTable>, LootTable.Builder> mapx = this.map.remove(entityType);
                    if (mapx != null) {
                        new IllegalStateException(String.format(Locale.ROOT, "Weird loottables '%s' for '%s', not a LivingEntity so should not have loot", mapx.keySet().stream().map(resourceKey -> resourceKey.identifier().toString()).collect((Collector<? super Object, ?, String>)Collectors.joining(",")), reference.key().identifier()));
                        throw;
                    }
                }
            }
            return;
        });
        if (!this.map.isEmpty()) {
            throw new IllegalStateException("Created loot tables for entities not supported by datapack: " + String.valueOf(this.map.keySet()));
        }
    }
    
    protected LootItemCondition.Builder killedByFrog(final HolderGetter<EntityType<?>> entityTypeRegistry) {
        return DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().source(EntityPredicate.Builder.entity().of(entityTypeRegistry, EntityType.FROG)));
    }
    
    protected LootItemCondition.Builder killedByFrogVariant(final HolderGetter<EntityType<?>> entityTypeRegistry, final HolderGetter<FrogVariant> variantRegistry, final ResourceKey<FrogVariant> variantKey) {
        return DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().source(EntityPredicate.Builder.entity().of(entityTypeRegistry, EntityType.FROG).components(DataComponentMatchers.Builder.components().exact(DataComponentExactPredicate.expect(DataComponents.FROG_VARIANT, variantRegistry.getOrThrow(variantKey))).build())));
    }
    
    protected void add(final EntityType<?> entityType, final LootTable.Builder builder) {
        this.add(entityType, entityType.getDefaultLootTable().orElseThrow(() -> new IllegalStateException("Entity " + String.valueOf(entityType) + " has no loot table")), builder);
    }
    
    protected void add(final EntityType<?> entityType, final ResourceKey<LootTable> defaultLootTable, final LootTable.Builder builder) {
        this.map.computeIfAbsent(entityType, entityType1 -> new HashMap()).put(defaultLootTable, builder);
    }
}
