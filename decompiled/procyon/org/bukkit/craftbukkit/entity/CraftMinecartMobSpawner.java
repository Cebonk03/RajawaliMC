// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BaseSpawner;
import java.util.List;
import java.util.Collection;
import org.bukkit.block.spawner.SpawnerEntry;
import org.bukkit.block.spawner.SpawnRule;
import org.bukkit.craftbukkit.block.CraftCreatureSpawner;
import org.bukkit.entity.EntitySnapshot;
import net.minecraft.util.RandomSource;
import com.google.common.base.Preconditions;
import net.minecraft.util.random.WeightedList;
import java.util.Optional;
import net.minecraft.world.level.SpawnData;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import org.bukkit.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.spawner.PaperSharedSpawnerLogic;
import org.bukkit.entity.minecart.SpawnerMinecart;

public class CraftMinecartMobSpawner extends CraftMinecart implements SpawnerMinecart, PaperSharedSpawnerLogic
{
    public CraftMinecartMobSpawner(final CraftServer server, final MinecartSpawner entity) {
        super(server, entity);
    }
    
    @Override
    public MinecartSpawner getHandle() {
        return (MinecartSpawner)super.entity;
    }
    
    @Override
    public EntityType getSpawnedType() {
        final SpawnData spawnData = this.getHandle().getSpawner().nextSpawnData;
        if (spawnData == null) {
            return null;
        }
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "getSpawnedType@" + String.valueOf(this.getUniqueId()), CraftMinecartMobSpawner.LOGGER)) {
            final Optional<net.minecraft.world.entity.EntityType<?>> type = net.minecraft.world.entity.EntityType.by(TagValueInput.create(problemReporter, this.getHandle().registryAccess(), spawnData.getEntityToSpawn()));
            return type.map((Function<? super net.minecraft.world.entity.EntityType<?>, ? extends EntityType>)CraftEntityType::minecraftToBukkit).orElse(null);
        }
    }
    
    @Override
    public void setSpawnedType(final EntityType entityType) {
        if (entityType == null) {
            this.getHandle().getSpawner().spawnPotentials = WeightedList.of();
            this.getHandle().getSpawner().nextSpawnData = new SpawnData();
            return;
        }
        Preconditions.checkArgument(entityType != EntityType.UNKNOWN, "Can't spawn EntityType %s from mob spawners!", entityType);
        final RandomSource rand = this.getHandle().level().getRandom();
        this.getHandle().getSpawner().setEntityId(CraftEntityType.bukkitToMinecraft(entityType), this.getHandle().level(), rand, this.getHandle().blockPosition());
    }
    
    @Override
    public EntitySnapshot getSpawnedEntity() {
        final SpawnData spawnData = this.getHandle().getSpawner().nextSpawnData;
        if (spawnData == null) {
            return null;
        }
        return CraftEntitySnapshot.create(spawnData.getEntityToSpawn());
    }
    
    @Override
    public void setSpawnedEntity(final EntitySnapshot snapshot) {
        CraftCreatureSpawner.setSpawnedEntity(this.getHandle().getSpawner(), snapshot, null, null);
    }
    
    @Override
    public void setSpawnedEntity(final SpawnerEntry spawnerEntry) {
        Preconditions.checkArgument(spawnerEntry != null, (Object)"Entry cannot be null");
        CraftCreatureSpawner.setSpawnedEntity(this.getHandle().getSpawner(), spawnerEntry.getSnapshot(), spawnerEntry.getSpawnRule(), spawnerEntry.getEquipment());
    }
    
    @Override
    public void addPotentialSpawn(final EntitySnapshot snapshot, final int weight, final SpawnRule spawnRule) {
        CraftCreatureSpawner.addPotentialSpawn(this.getHandle().getSpawner(), snapshot, weight, spawnRule, null);
    }
    
    @Override
    public void addPotentialSpawn(final SpawnerEntry spawnerEntry) {
        Preconditions.checkArgument(spawnerEntry != null, (Object)"Entry cannot be null");
        CraftCreatureSpawner.addPotentialSpawn(this.getHandle().getSpawner(), spawnerEntry.getSnapshot(), spawnerEntry.getSpawnWeight(), spawnerEntry.getSpawnRule(), spawnerEntry.getEquipment());
    }
    
    @Override
    public void setPotentialSpawns(final Collection<SpawnerEntry> entries) {
        CraftCreatureSpawner.setPotentialSpawns(this.getHandle().getSpawner(), entries);
    }
    
    @Override
    public List<SpawnerEntry> getPotentialSpawns() {
        return CraftCreatureSpawner.getPotentialSpawns(this.getHandle().getSpawner());
    }
    
    @Override
    public int getDelay() {
        return this.getHandle().getSpawner().spawnDelay;
    }
    
    @Override
    public void setDelay(final int delay) {
        this.getHandle().getSpawner().spawnDelay = delay;
    }
    
    @Override
    public int getMinSpawnDelay() {
        return this.getHandle().getSpawner().minSpawnDelay;
    }
    
    @Override
    public void setMinSpawnDelay(final int spawnDelay) {
        Preconditions.checkArgument(spawnDelay <= this.getMaxSpawnDelay(), (Object)"Minimum Spawn Delay must be less than or equal to Maximum Spawn Delay");
        this.getHandle().getSpawner().minSpawnDelay = spawnDelay;
    }
    
    @Override
    public int getMaxSpawnDelay() {
        return this.getHandle().getSpawner().maxSpawnDelay;
    }
    
    @Override
    public void setMaxSpawnDelay(final int spawnDelay) {
        Preconditions.checkArgument(spawnDelay > 0, (Object)"Maximum Spawn Delay must be greater than 0.");
        Preconditions.checkArgument(spawnDelay >= this.getMinSpawnDelay(), (Object)"Maximum Spawn Delay must be greater than or equal to Minimum Spawn Delay");
        this.getHandle().getSpawner().maxSpawnDelay = spawnDelay;
    }
    
    @Override
    public int getMaxNearbyEntities() {
        return this.getHandle().getSpawner().maxNearbyEntities;
    }
    
    @Override
    public void setMaxNearbyEntities(final int maxNearbyEntities) {
        this.getHandle().getSpawner().maxNearbyEntities = maxNearbyEntities;
    }
    
    @Override
    public int getSpawnCount() {
        return this.getHandle().getSpawner().spawnCount;
    }
    
    @Override
    public void setSpawnCount(final int count) {
        this.getHandle().getSpawner().spawnCount = count;
    }
    
    @Override
    public int getRequiredPlayerRange() {
        return this.getHandle().getSpawner().requiredPlayerRange;
    }
    
    @Override
    public void setRequiredPlayerRange(final int requiredPlayerRange) {
        this.getHandle().getSpawner().requiredPlayerRange = requiredPlayerRange;
    }
    
    @Override
    public int getSpawnRange() {
        return this.getHandle().getSpawner().spawnRange;
    }
    
    @Override
    public void setSpawnRange(final int spawnRange) {
        this.getHandle().getSpawner().spawnRange = spawnRange;
    }
    
    @Override
    public net.minecraft.world.level.BaseSpawner getSpawner() {
        return this.getHandle().getSpawner();
    }
    
    @Override
    public Level getInternalWorld() {
        return this.getHandle().level();
    }
    
    @Override
    public RegistryAccess getRegistryAccess() {
        return this.getHandle().registryAccess();
    }
    
    @Override
    public BlockPos getInternalPosition() {
        return this.getHandle().blockPosition();
    }
}
