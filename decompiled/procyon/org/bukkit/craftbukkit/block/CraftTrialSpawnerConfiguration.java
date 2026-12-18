// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import org.bukkit.craftbukkit.CraftLootTable;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.nbt.CompoundTag;
import org.bukkit.block.spawner.SpawnerEntry;
import org.bukkit.block.spawner.SpawnRule;
import org.bukkit.craftbukkit.entity.CraftEntitySnapshot;
import org.bukkit.entity.EntitySnapshot;
import net.minecraft.core.registries.BuiltInRegistries;
import com.google.common.base.Preconditions;
import java.util.Optional;
import java.util.function.Function;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.ProblemReporter;
import org.bukkit.entity.EntityType;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.SpawnData;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import org.slf4j.Logger;
import org.bukkit.spawner.TrialSpawnerConfiguration;

public class CraftTrialSpawnerConfiguration implements TrialSpawnerConfiguration
{
    private static final Logger LOGGER;
    private final TrialSpawnerBlockEntity snapshot;
    private int spawnRange;
    private float totalMobs;
    private float simultaneousMobs;
    private float totalMobsAddedPerPlayer;
    private float simultaneousMobsAddedPerPlayer;
    private int ticksBetweenSpawn;
    private WeightedList<SpawnData> spawnPotentialsDefinition;
    private WeightedList<ResourceKey<LootTable>> lootTablesToEject;
    private ResourceKey<LootTable> itemsToDropWhenOminous;
    
    public CraftTrialSpawnerConfiguration(final TrialSpawnerConfig minecraft, final TrialSpawnerBlockEntity snapshot) {
        this.snapshot = snapshot;
        this.spawnRange = minecraft.spawnRange();
        this.totalMobs = minecraft.totalMobs();
        this.simultaneousMobs = minecraft.simultaneousMobs();
        this.totalMobsAddedPerPlayer = minecraft.totalMobsAddedPerPlayer();
        this.simultaneousMobsAddedPerPlayer = minecraft.simultaneousMobsAddedPerPlayer();
        this.ticksBetweenSpawn = minecraft.ticksBetweenSpawn();
        this.spawnPotentialsDefinition = minecraft.spawnPotentialsDefinition();
        this.lootTablesToEject = minecraft.lootTablesToEject();
        this.itemsToDropWhenOminous = minecraft.itemsToDropWhenOminous();
    }
    
    @Override
    public EntityType getSpawnedType() {
        if (this.spawnPotentialsDefinition.isEmpty()) {
            return null;
        }
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "TrialSpawnerConfiguration@" + this.snapshot.getBlockPos().toShortString(), CraftTrialSpawnerConfiguration.LOGGER)) {
            final Optional<net.minecraft.world.entity.EntityType<?>> type = net.minecraft.world.entity.EntityType.by(TagValueInput.createGlobal(problemReporter, this.spawnPotentialsDefinition.unwrap().getFirst().value().getEntityToSpawn()));
            return type.map((Function<? super net.minecraft.world.entity.EntityType<?>, ? extends EntityType>)CraftEntityType::minecraftToBukkit).orElse(null);
        }
    }
    
    @Override
    public void setSpawnedType(final EntityType entityType) {
        if (entityType == null) {
            this.getTrialData().nextSpawnData = Optional.empty();
            this.spawnPotentialsDefinition = WeightedList.of();
            return;
        }
        Preconditions.checkArgument(entityType != EntityType.UNKNOWN, "Can't spawn EntityType %s from mob spawners!", entityType);
        final SpawnData data = new SpawnData();
        data.getEntityToSpawn().putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(CraftEntityType.bukkitToMinecraft(entityType)).toString());
        this.getTrialData().nextSpawnData = Optional.of(data);
        this.spawnPotentialsDefinition = WeightedList.of(data);
    }
    
    @Override
    public float getBaseSpawnsBeforeCooldown() {
        return this.totalMobs;
    }
    
    @Override
    public void setBaseSpawnsBeforeCooldown(final float amount) {
        this.totalMobs = amount;
    }
    
    @Override
    public float getBaseSimultaneousEntities() {
        return this.simultaneousMobs;
    }
    
    @Override
    public void setBaseSimultaneousEntities(final float amount) {
        this.simultaneousMobs = amount;
    }
    
    @Override
    public float getAdditionalSpawnsBeforeCooldown() {
        return this.totalMobsAddedPerPlayer;
    }
    
    @Override
    public void setAdditionalSpawnsBeforeCooldown(final float amount) {
        this.totalMobsAddedPerPlayer = amount;
    }
    
    @Override
    public float getAdditionalSimultaneousEntities() {
        return this.simultaneousMobsAddedPerPlayer;
    }
    
    @Override
    public void setAdditionalSimultaneousEntities(final float amount) {
        this.simultaneousMobsAddedPerPlayer = amount;
    }
    
    @Override
    public int getDelay() {
        return this.ticksBetweenSpawn;
    }
    
    @Override
    public void setDelay(final int delay) {
        Preconditions.checkArgument(delay >= 0, (Object)"Delay cannot be less than 0");
        this.ticksBetweenSpawn = delay;
    }
    
    @Override
    public int getSpawnRange() {
        return this.spawnRange;
    }
    
    @Override
    public void setSpawnRange(final int spawnRange) {
        this.spawnRange = spawnRange;
    }
    
    @Override
    public EntitySnapshot getSpawnedEntity() {
        final WeightedList<SpawnData> potentials = this.spawnPotentialsDefinition;
        if (potentials.isEmpty()) {
            return null;
        }
        return CraftEntitySnapshot.create(potentials.unwrap().get(0).value().getEntityToSpawn());
    }
    
    @Override
    public void setSpawnedEntity(final EntitySnapshot snapshot) {
        this.setSpawnedEntity(snapshot, null, null);
    }
    
    @Override
    public void setSpawnedEntity(final SpawnerEntry spawnerEntry) {
        Preconditions.checkArgument(spawnerEntry != null, (Object)"Entry cannot be null");
        this.setSpawnedEntity(spawnerEntry.getSnapshot(), spawnerEntry.getSpawnRule(), spawnerEntry.getEquipment());
    }
    
    private void setSpawnedEntity(final EntitySnapshot snapshot, final SpawnRule spawnRule, final SpawnerEntry.Equipment equipment) {
        if (snapshot == null) {
            this.getTrialData().nextSpawnData = Optional.empty();
            this.spawnPotentialsDefinition = WeightedList.of();
            return;
        }
        final CompoundTag compoundTag = ((CraftEntitySnapshot)snapshot).getData();
        final SpawnData data = new SpawnData(compoundTag, Optional.ofNullable(CraftCreatureSpawner.toMinecraftRule(spawnRule)), CraftCreatureSpawner.getEquipment(equipment));
        this.getTrialData().nextSpawnData = Optional.of(data);
        this.spawnPotentialsDefinition = WeightedList.of(data);
    }
    
    @Override
    public void addPotentialSpawn(final EntitySnapshot snapshot, final int weight, final SpawnRule spawnRule) {
        this.addPotentialSpawn(snapshot, weight, spawnRule, null);
    }
    
    private void addPotentialSpawn(final EntitySnapshot snapshot, final int weight, final SpawnRule spawnRule, final SpawnerEntry.Equipment equipment) {
        Preconditions.checkArgument(snapshot != null, (Object)"Snapshot cannot be null");
        final CompoundTag compoundTag = ((CraftEntitySnapshot)snapshot).getData();
        final WeightedList.Builder<SpawnData> builder = WeightedList.builder();
        this.spawnPotentialsDefinition.unwrap().forEach(entry -> builder.add(entry.value(), entry.weight()));
        builder.add(new SpawnData(compoundTag, Optional.ofNullable(CraftCreatureSpawner.toMinecraftRule(spawnRule)), CraftCreatureSpawner.getEquipment(equipment)), weight);
        this.spawnPotentialsDefinition = builder.build();
    }
    
    @Override
    public void addPotentialSpawn(final SpawnerEntry spawnerEntry) {
        Preconditions.checkArgument(spawnerEntry != null, (Object)"Entry cannot be null");
        this.addPotentialSpawn(spawnerEntry.getSnapshot(), spawnerEntry.getSpawnWeight(), spawnerEntry.getSpawnRule(), spawnerEntry.getEquipment());
    }
    
    @Override
    public void setPotentialSpawns(final Collection<SpawnerEntry> entries) {
        Preconditions.checkArgument(entries != null, (Object)"Entries cannot be null");
        final WeightedList.Builder<SpawnData> builder = WeightedList.builder();
        for (final SpawnerEntry spawnerEntry : entries) {
            final CompoundTag compoundTag = ((CraftEntitySnapshot)spawnerEntry.getSnapshot()).getData();
            builder.add(new SpawnData(compoundTag, Optional.ofNullable(CraftCreatureSpawner.toMinecraftRule(spawnerEntry.getSpawnRule())), CraftCreatureSpawner.getEquipment(spawnerEntry.getEquipment())), spawnerEntry.getSpawnWeight());
        }
        this.spawnPotentialsDefinition = builder.build();
    }
    
    @Override
    public List<SpawnerEntry> getPotentialSpawns() {
        final List<SpawnerEntry> entries = new ArrayList<SpawnerEntry>();
        for (final Weighted<SpawnData> entry : this.spawnPotentialsDefinition.unwrap()) {
            final CraftEntitySnapshot snapshot = CraftEntitySnapshot.create(entry.value().getEntityToSpawn());
            if (snapshot != null) {
                final SpawnRule rule = entry.value().customSpawnRules().map((Function<? super SpawnData.CustomSpawnRules, ? extends SpawnRule>)CraftCreatureSpawner::fromMinecraftRule).orElse(null);
                entries.add(new SpawnerEntry(snapshot, entry.weight(), rule));
            }
        }
        return entries;
    }
    
    @Override
    public Map<org.bukkit.loot.LootTable, Integer> getPossibleRewards() {
        final Map<org.bukkit.loot.LootTable, Integer> tables = new HashMap<org.bukkit.loot.LootTable, Integer>();
        for (final Weighted<ResourceKey<LootTable>> entry : this.lootTablesToEject.unwrap()) {
            final org.bukkit.loot.LootTable table = CraftLootTable.minecraftToBukkit(entry.value());
            if (table != null) {
                tables.put(table, entry.weight());
            }
        }
        return tables;
    }
    
    @Override
    public void addPossibleReward(final org.bukkit.loot.LootTable table, final int weight) {
        Preconditions.checkArgument(table != null, (Object)"Table cannot be null");
        Preconditions.checkArgument(weight >= 1, (Object)"Weight must be at least 1");
        final WeightedList.Builder<ResourceKey<LootTable>> builder = WeightedList.builder();
        this.lootTablesToEject.unwrap().forEach(entry -> builder.add(entry.value(), entry.weight()));
        builder.add(CraftLootTable.bukkitToMinecraft(table), weight);
        this.lootTablesToEject = builder.build();
    }
    
    @Override
    public void removePossibleReward(final org.bukkit.loot.LootTable table) {
        Preconditions.checkArgument(table != null, (Object)"Key cannot be null");
        final ResourceKey<LootTable> minecraftKey = CraftLootTable.bukkitToMinecraft(table);
        final WeightedList.Builder<ResourceKey<LootTable>> builder = WeightedList.builder();
        for (final Weighted<ResourceKey<LootTable>> entry : this.lootTablesToEject.unwrap()) {
            if (!entry.value().equals(minecraftKey)) {
                builder.add(entry.value(), entry.weight());
            }
        }
        this.lootTablesToEject = builder.build();
    }
    
    @Override
    public void setPossibleRewards(final Map<org.bukkit.loot.LootTable, Integer> rewards) {
        if (rewards == null || rewards.isEmpty()) {
            this.lootTablesToEject = WeightedList.of();
            return;
        }
        final WeightedList.Builder<ResourceKey<LootTable>> builder = WeightedList.builder();
        rewards.forEach((table, weight) -> {
            Preconditions.checkArgument(table != null, (Object)"Table cannot be null");
            Preconditions.checkArgument(weight >= 1, (Object)"Weight must be at least 1");
            builder.add(CraftLootTable.bukkitToMinecraft(table), weight);
            return;
        });
        this.lootTablesToEject = builder.build();
    }
    
    @Override
    public int getRequiredPlayerRange() {
        return this.snapshot.trialSpawner.getRequiredPlayerRange();
    }
    
    @Override
    public void setRequiredPlayerRange(final int requiredPlayerRange) {
        this.snapshot.trialSpawner.config = this.snapshot.trialSpawner.config.overrideRequiredPlayerRange(requiredPlayerRange);
    }
    
    private TrialSpawnerStateData getTrialData() {
        return this.snapshot.getTrialSpawner().getStateData();
    }
    
    protected TrialSpawnerConfig toMinecraft() {
        return new TrialSpawnerConfig(this.spawnRange, this.totalMobs, this.simultaneousMobs, this.totalMobsAddedPerPlayer, this.simultaneousMobsAddedPerPlayer, this.ticksBetweenSpawn, this.spawnPotentialsDefinition, this.lootTablesToEject, this.itemsToDropWhenOminous);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
