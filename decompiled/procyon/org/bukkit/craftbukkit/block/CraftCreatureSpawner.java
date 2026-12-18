// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import java.util.HashMap;
import java.util.stream.Collectors;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.inventory.EquipmentSlot;
import java.util.Map;
import org.bukkit.craftbukkit.CraftLootTable;
import net.minecraft.world.entity.EquipmentTable;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.random.Weighted;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.BaseSpawner;
import org.bukkit.block.spawner.SpawnerEntry;
import org.bukkit.block.spawner.SpawnRule;
import org.bukkit.craftbukkit.entity.CraftEntitySnapshot;
import org.bukkit.entity.EntitySnapshot;
import net.minecraft.util.RandomSource;
import com.google.common.base.Preconditions;
import net.minecraft.util.random.WeightedList;
import java.util.Optional;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.SpawnData;
import java.util.function.Function;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import org.bukkit.entity.EntityType;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.spawner.PaperSharedSpawnerLogic;
import org.bukkit.block.CreatureSpawner;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;

public class CraftCreatureSpawner extends CraftBlockEntityState<SpawnerBlockEntity> implements CreatureSpawner, PaperSharedSpawnerLogic
{
    public CraftCreatureSpawner(final World world, final SpawnerBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftCreatureSpawner(final CraftCreatureSpawner state, final Location location) {
        super(state, location);
    }
    
    @Override
    public EntityType getSpawnedType() {
        final SpawnData spawnData = this.getSnapshot().getSpawner().nextSpawnData;
        if (spawnData == null) {
            return null;
        }
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(() -> "spawner@" + String.valueOf(this.getLocation()), CraftCreatureSpawner.LOGGER)) {
            final ValueInput valueInput = TagValueInput.create(scopedCollector, this.getRegistryAccess(), spawnData.entityToSpawn());
            final Optional<net.minecraft.world.entity.EntityType<?>> type = net.minecraft.world.entity.EntityType.by(valueInput);
            return type.map((Function<? super net.minecraft.world.entity.EntityType<?>, ? extends EntityType>)CraftEntityType::minecraftToBukkit).orElse(null);
        }
    }
    
    @Override
    public void setSpawnedType(final EntityType entityType) {
        if (entityType == null) {
            this.getSnapshot().getSpawner().spawnPotentials = WeightedList.of();
            this.getSnapshot().getSpawner().nextSpawnData = new SpawnData();
            return;
        }
        Preconditions.checkArgument(entityType != EntityType.UNKNOWN, "Can't spawn EntityType %s from mob spawners!", entityType);
        final RandomSource rand = this.isPlaced() ? this.getWorldHandle().getRandom() : RandomSource.create();
        this.getSnapshot().setEntityId(CraftEntityType.bukkitToMinecraft(entityType), rand);
    }
    
    @Override
    public EntitySnapshot getSpawnedEntity() {
        final SpawnData spawnData = this.getSnapshot().getSpawner().nextSpawnData;
        if (spawnData == null) {
            return null;
        }
        return CraftEntitySnapshot.create(spawnData.getEntityToSpawn());
    }
    
    @Override
    public void setSpawnedEntity(final EntitySnapshot snapshot) {
        setSpawnedEntity(this.getSnapshot().getSpawner(), snapshot, null, null);
    }
    
    @Override
    public void setSpawnedEntity(final SpawnerEntry spawnerEntry) {
        Preconditions.checkArgument(spawnerEntry != null, (Object)"Entry cannot be null");
        setSpawnedEntity(this.getSnapshot().getSpawner(), spawnerEntry.getSnapshot(), spawnerEntry.getSpawnRule(), spawnerEntry.getEquipment());
    }
    
    public static void setSpawnedEntity(final net.minecraft.world.level.BaseSpawner spawner, final EntitySnapshot snapshot, final SpawnRule spawnRule, final SpawnerEntry.Equipment equipment) {
        spawner.spawnPotentials = WeightedList.of();
        if (snapshot == null) {
            spawner.nextSpawnData = new SpawnData();
            return;
        }
        final CompoundTag compoundTag = ((CraftEntitySnapshot)snapshot).getData();
        spawner.nextSpawnData = new SpawnData(compoundTag, Optional.ofNullable(toMinecraftRule(spawnRule)), getEquipment(equipment));
    }
    
    @Override
    public void addPotentialSpawn(final EntitySnapshot snapshot, final int weight, final SpawnRule spawnRule) {
        addPotentialSpawn(this.getSnapshot().getSpawner(), snapshot, weight, spawnRule, null);
    }
    
    public static void addPotentialSpawn(final net.minecraft.world.level.BaseSpawner spawner, final EntitySnapshot snapshot, final int weight, final SpawnRule spawnRule, final SpawnerEntry.Equipment equipment) {
        Preconditions.checkArgument(snapshot != null, (Object)"Snapshot cannot be null");
        final CompoundTag compoundTag = ((CraftEntitySnapshot)snapshot).getData();
        final WeightedList.Builder<SpawnData> builder = WeightedList.builder();
        spawner.spawnPotentials.unwrap().forEach(entry -> builder.add(entry.value(), entry.weight()));
        builder.add(new SpawnData(compoundTag, Optional.ofNullable(toMinecraftRule(spawnRule)), getEquipment(equipment)), weight);
        spawner.spawnPotentials = builder.build();
    }
    
    @Override
    public void addPotentialSpawn(final SpawnerEntry spawnerEntry) {
        Preconditions.checkArgument(spawnerEntry != null, (Object)"Entry cannot be null");
        this.addPotentialSpawn(spawnerEntry.getSnapshot(), spawnerEntry.getSpawnWeight(), spawnerEntry.getSpawnRule());
    }
    
    @Override
    public void setPotentialSpawns(final Collection<SpawnerEntry> entries) {
        setPotentialSpawns(this.getSnapshot().getSpawner(), entries);
    }
    
    public static void setPotentialSpawns(final net.minecraft.world.level.BaseSpawner spawner, final Collection<SpawnerEntry> entries) {
        Preconditions.checkArgument(entries != null, (Object)"Entries cannot be null");
        final WeightedList.Builder<SpawnData> builder = WeightedList.builder();
        for (final SpawnerEntry spawnerEntry : entries) {
            final CompoundTag compoundTag = ((CraftEntitySnapshot)spawnerEntry.getSnapshot()).getData();
            builder.add(new SpawnData(compoundTag, Optional.ofNullable(toMinecraftRule(spawnerEntry.getSpawnRule())), getEquipment(spawnerEntry.getEquipment())), spawnerEntry.getSpawnWeight());
        }
        spawner.spawnPotentials = builder.build();
    }
    
    @Override
    public List<SpawnerEntry> getPotentialSpawns() {
        return getPotentialSpawns(this.getSnapshot().getSpawner());
    }
    
    public static List<SpawnerEntry> getPotentialSpawns(final net.minecraft.world.level.BaseSpawner spawner) {
        final List<SpawnerEntry> entries = new ArrayList<SpawnerEntry>();
        for (final Weighted<SpawnData> entry : spawner.spawnPotentials.unwrap()) {
            final CraftEntitySnapshot snapshot = CraftEntitySnapshot.create(entry.value().getEntityToSpawn());
            if (snapshot != null) {
                final SpawnRule rule = entry.value().customSpawnRules().map((Function<? super SpawnData.CustomSpawnRules, ? extends SpawnRule>)CraftCreatureSpawner::fromMinecraftRule).orElse(null);
                entries.add(new SpawnerEntry(snapshot, entry.weight(), rule, getEquipment(entry.value().equipment())));
            }
        }
        return entries;
    }
    
    public static SpawnData.CustomSpawnRules toMinecraftRule(final SpawnRule rule) {
        if (rule == null) {
            return null;
        }
        return new SpawnData.CustomSpawnRules(new InclusiveRange<Integer>(rule.getMinBlockLight(), rule.getMaxBlockLight()), new InclusiveRange<Integer>(rule.getMinSkyLight(), rule.getMaxSkyLight()));
    }
    
    public static SpawnRule fromMinecraftRule(final SpawnData.CustomSpawnRules rule) {
        final InclusiveRange<Integer> blockLight = rule.blockLightLimit();
        final InclusiveRange<Integer> skyLight = rule.skyLightLimit();
        return new SpawnRule(blockLight.maxInclusive(), blockLight.maxInclusive(), skyLight.minInclusive(), skyLight.maxInclusive());
    }
    
    @Override
    public String getCreatureTypeName() {
        final SpawnData spawnData = this.getSnapshot().getSpawner().nextSpawnData;
        if (spawnData == null) {
            return null;
        }
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(() -> "spawner@" + String.valueOf(this.getLocation()), CraftCreatureSpawner.LOGGER)) {
            final ValueInput valueInput = TagValueInput.create(scopedCollector, this.getRegistryAccess(), spawnData.getEntityToSpawn());
            final Optional<net.minecraft.world.entity.EntityType<?>> type = net.minecraft.world.entity.EntityType.by(valueInput);
            return type.map((Function<? super net.minecraft.world.entity.EntityType<?>, ?>)CraftEntityType::minecraftToBukkit).map((Function<? super Object, ? extends String>)CraftEntityType::bukkitToString).orElse(null);
        }
    }
    
    @Override
    public void setCreatureTypeByName(final String creatureType) {
        final EntityType type = CraftEntityType.stringToBukkit(creatureType);
        if (type == null) {
            this.setSpawnedType(null);
            return;
        }
        this.setSpawnedType(type);
    }
    
    @Override
    public int getDelay() {
        return this.getSnapshot().getSpawner().spawnDelay;
    }
    
    @Override
    public void setDelay(final int delay) {
        this.getSnapshot().getSpawner().spawnDelay = delay;
    }
    
    @Override
    public int getMinSpawnDelay() {
        return this.getSnapshot().getSpawner().minSpawnDelay;
    }
    
    @Override
    public void setMinSpawnDelay(final int spawnDelay) {
        Preconditions.checkArgument(spawnDelay <= this.getMaxSpawnDelay(), (Object)"Minimum Spawn Delay must be less than or equal to Maximum Spawn Delay");
        this.getSnapshot().getSpawner().minSpawnDelay = spawnDelay;
    }
    
    @Override
    public int getMaxSpawnDelay() {
        return this.getSnapshot().getSpawner().maxSpawnDelay;
    }
    
    @Override
    public void setMaxSpawnDelay(final int spawnDelay) {
        Preconditions.checkArgument(spawnDelay > 0, (Object)"Maximum Spawn Delay must be greater than 0.");
        Preconditions.checkArgument(spawnDelay >= this.getMinSpawnDelay(), (Object)"Maximum Spawn Delay must be greater than or equal to Minimum Spawn Delay");
        this.getSnapshot().getSpawner().maxSpawnDelay = spawnDelay;
    }
    
    @Override
    public int getMaxNearbyEntities() {
        return this.getSnapshot().getSpawner().maxNearbyEntities;
    }
    
    @Override
    public void setMaxNearbyEntities(final int maxNearbyEntities) {
        this.getSnapshot().getSpawner().maxNearbyEntities = maxNearbyEntities;
    }
    
    @Override
    public int getSpawnCount() {
        return this.getSnapshot().getSpawner().spawnCount;
    }
    
    @Override
    public void setSpawnCount(final int count) {
        this.getSnapshot().getSpawner().spawnCount = count;
    }
    
    @Override
    public int getRequiredPlayerRange() {
        return this.getSnapshot().getSpawner().requiredPlayerRange;
    }
    
    @Override
    public void setRequiredPlayerRange(final int requiredPlayerRange) {
        this.getSnapshot().getSpawner().requiredPlayerRange = requiredPlayerRange;
    }
    
    @Override
    public int getSpawnRange() {
        return this.getSnapshot().getSpawner().spawnRange;
    }
    
    @Override
    public void setSpawnRange(final int spawnRange) {
        this.getSnapshot().getSpawner().spawnRange = spawnRange;
    }
    
    @Override
    public CraftCreatureSpawner copy() {
        return new CraftCreatureSpawner(this, null);
    }
    
    @Override
    public CraftCreatureSpawner copy(final Location location) {
        return new CraftCreatureSpawner(this, location);
    }
    
    public static Optional<EquipmentTable> getEquipment(final SpawnerEntry.Equipment bukkit) {
        if (bukkit == null) {
            return Optional.empty();
        }
        return Optional.of(new EquipmentTable(CraftLootTable.bukkitToMinecraft(bukkit.getEquipmentLootTable()), (Map<net.minecraft.world.entity.EquipmentSlot, Float>)bukkit.getDropChances().entrySet().stream().collect(Collectors.toMap(entry -> CraftEquipmentSlot.getNMS(entry.getKey()), (Function<? super Object, ?>)Map.Entry::getValue))));
    }
    
    public static SpawnerEntry.Equipment getEquipment(final Optional<EquipmentTable> optional) {
        return optional.map(nms -> {
            new SpawnerEntry.Equipment(CraftLootTable.minecraftToBukkit(nms.lootTable()), new HashMap<EquipmentSlot, Float>((Map<? extends EquipmentSlot, ? extends Float>)nms.slotDropChances().entrySet().stream().collect(Collectors.toMap(entry -> CraftEquipmentSlot.getSlot(entry.getKey()), (Function<? super Object, ?>)Map.Entry::getValue))));
            return;
        }).orElse(null);
    }
    
    @Override
    public boolean isActivated() {
        this.requirePlaced();
        return super.isActivated();
    }
    
    @Override
    public void resetTimer() {
        this.requirePlaced();
        super.resetTimer();
    }
    
    @Override
    public void setNextSpawnData(final SpawnData spawnData) {
        this.getSpawner().setNextSpawnData(this.isPlaced() ? this.getInternalWorld() : null, this.getInternalPosition(), spawnData);
    }
    
    @Override
    public net.minecraft.world.level.BaseSpawner getSpawner() {
        return this.getSnapshot().getSpawner();
    }
    
    @Override
    public BlockPos getInternalPosition() {
        return this.getPosition();
    }
    
    @Override
    public Level getInternalWorld() {
        return super.world.getHandle();
    }
}
