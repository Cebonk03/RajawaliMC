// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.trialspawner;

import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.util.Function9;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.SpawnData;
import net.minecraft.util.random.WeightedList;

record TrialSpawnerConfig(int spawnRange, float totalMobs, float simultaneousMobs, float totalMobsAddedPerPlayer, float simultaneousMobsAddedPerPlayer, int ticksBetweenSpawn, WeightedList<SpawnData> spawnPotentialsDefinition, WeightedList<ResourceKey<LootTable>> lootTablesToEject, ResourceKey<LootTable> itemsToDropWhenOminous) {
    public static final TrialSpawnerConfig DEFAULT;
    public static final Codec<TrialSpawnerConfig> DIRECT_CODEC;
    public static final Codec<Holder<TrialSpawnerConfig>> CODEC;
    
    public int calculateTargetTotalMobs(final int players) {
        return (int)Math.floor(this.totalMobs + this.totalMobsAddedPerPlayer * players);
    }
    
    public int calculateTargetSimultaneousMobs(final int players) {
        return (int)Math.floor(this.simultaneousMobs + this.simultaneousMobsAddedPerPlayer * players);
    }
    
    public long ticksBetweenItemSpawners() {
        return 160L;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public TrialSpawnerConfig withSpawning(final EntityType<?> entityType) {
        final CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString());
        final SpawnData spawnData = new SpawnData(compoundTag, Optional.empty(), Optional.empty());
        return new TrialSpawnerConfig(this.spawnRange, this.totalMobs, this.simultaneousMobs, this.totalMobsAddedPerPlayer, this.simultaneousMobsAddedPerPlayer, this.ticksBetweenSpawn, WeightedList.of(spawnData), this.lootTablesToEject, this.itemsToDropWhenOminous);
    }
    
    static {
        DEFAULT = builder().build();
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.intRange(1, 128).optionalFieldOf("spawn_range", TrialSpawnerConfig.DEFAULT.spawnRange).forGetter(TrialSpawnerConfig::spawnRange), Codec.floatRange(0.0f, Float.MAX_VALUE).optionalFieldOf("total_mobs", TrialSpawnerConfig.DEFAULT.totalMobs).forGetter(TrialSpawnerConfig::totalMobs), Codec.floatRange(0.0f, Float.MAX_VALUE).optionalFieldOf("simultaneous_mobs", TrialSpawnerConfig.DEFAULT.simultaneousMobs).forGetter(TrialSpawnerConfig::simultaneousMobs), Codec.floatRange(0.0f, Float.MAX_VALUE).optionalFieldOf("total_mobs_added_per_player", TrialSpawnerConfig.DEFAULT.totalMobsAddedPerPlayer).forGetter(TrialSpawnerConfig::totalMobsAddedPerPlayer), Codec.floatRange(0.0f, Float.MAX_VALUE).optionalFieldOf("simultaneous_mobs_added_per_player", TrialSpawnerConfig.DEFAULT.simultaneousMobsAddedPerPlayer).forGetter(TrialSpawnerConfig::simultaneousMobsAddedPerPlayer), Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("ticks_between_spawn", TrialSpawnerConfig.DEFAULT.ticksBetweenSpawn).forGetter(TrialSpawnerConfig::ticksBetweenSpawn), SpawnData.LIST_CODEC.optionalFieldOf("spawn_potentials", WeightedList.of()).forGetter(TrialSpawnerConfig::spawnPotentialsDefinition), WeightedList.codec(LootTable.KEY_CODEC).optionalFieldOf("loot_tables_to_eject", TrialSpawnerConfig.DEFAULT.lootTablesToEject).forGetter(TrialSpawnerConfig::lootTablesToEject), LootTable.KEY_CODEC.optionalFieldOf("items_to_drop_when_ominous", TrialSpawnerConfig.DEFAULT.itemsToDropWhenOminous).forGetter(TrialSpawnerConfig::itemsToDropWhenOminous)).apply(instance, TrialSpawnerConfig::new));
        CODEC = RegistryFileCodec.create(Registries.TRIAL_SPAWNER_CONFIG, TrialSpawnerConfig.DIRECT_CODEC);
    }
    
    public static class Builder
    {
        private int spawnRange;
        private float totalMobs;
        private float simultaneousMobs;
        private float totalMobsAddedPerPlayer;
        private float simultaneousMobsAddedPerPlayer;
        private int ticksBetweenSpawn;
        private WeightedList<SpawnData> spawnPotentialsDefinition;
        private WeightedList<ResourceKey<LootTable>> lootTablesToEject;
        private ResourceKey<LootTable> itemsToDropWhenOminous;
        
        public Builder() {
            this.spawnRange = 4;
            this.totalMobs = 6.0f;
            this.simultaneousMobs = 2.0f;
            this.totalMobsAddedPerPlayer = 2.0f;
            this.simultaneousMobsAddedPerPlayer = 1.0f;
            this.ticksBetweenSpawn = 40;
            this.spawnPotentialsDefinition = WeightedList.of();
            this.lootTablesToEject = WeightedList.builder().add(BuiltInLootTables.SPAWNER_TRIAL_CHAMBER_CONSUMABLES).add(BuiltInLootTables.SPAWNER_TRIAL_CHAMBER_KEY).build();
            this.itemsToDropWhenOminous = BuiltInLootTables.SPAWNER_TRIAL_ITEMS_TO_DROP_WHEN_OMINOUS;
        }
        
        public Builder spawnRange(final int spawnRange) {
            this.spawnRange = spawnRange;
            return this;
        }
        
        public Builder totalMobs(final float totalMobs) {
            this.totalMobs = totalMobs;
            return this;
        }
        
        public Builder simultaneousMobs(final float simultaneousMobs) {
            this.simultaneousMobs = simultaneousMobs;
            return this;
        }
        
        public Builder totalMobsAddedPerPlayer(final float totalMobsAddedPerPlayer) {
            this.totalMobsAddedPerPlayer = totalMobsAddedPerPlayer;
            return this;
        }
        
        public Builder simultaneousMobsAddedPerPlayer(final float simultaneousMobsAddedPerPlayer) {
            this.simultaneousMobsAddedPerPlayer = simultaneousMobsAddedPerPlayer;
            return this;
        }
        
        public Builder ticksBetweenSpawn(final int ticksBetweenSpawn) {
            this.ticksBetweenSpawn = ticksBetweenSpawn;
            return this;
        }
        
        public Builder spawnPotentialsDefinition(final WeightedList<SpawnData> spawnPotentialsDefinition) {
            this.spawnPotentialsDefinition = spawnPotentialsDefinition;
            return this;
        }
        
        public Builder lootTablesToEject(final WeightedList<ResourceKey<LootTable>> lootTablesToEject) {
            this.lootTablesToEject = lootTablesToEject;
            return this;
        }
        
        public Builder itemsToDropWhenOminous(final ResourceKey<LootTable> itemsToDropWhenOminous) {
            this.itemsToDropWhenOminous = itemsToDropWhenOminous;
            return this;
        }
        
        public TrialSpawnerConfig build() {
            return new TrialSpawnerConfig(this.spawnRange, this.totalMobs, this.simultaneousMobs, this.totalMobsAddedPerPlayer, this.simultaneousMobsAddedPerPlayer, this.ticksBetweenSpawn, this.spawnPotentialsDefinition, this.lootTablesToEject, this.itemsToDropWhenOminous);
        }
    }
}
