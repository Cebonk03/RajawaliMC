// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.spawner;

import org.bukkit.inventory.EquipmentSlot;
import java.util.Map;
import org.bukkit.loot.LootTable;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.EntitySnapshot;

public class SpawnerEntry
{
    private EntitySnapshot snapshot;
    private int spawnWeight;
    private SpawnRule spawnRule;
    private Equipment equipment;
    
    public SpawnerEntry(@NotNull final EntitySnapshot snapshot, final int spawnWeight, @Nullable final SpawnRule spawnRule) {
        this(snapshot, spawnWeight, spawnRule, null);
    }
    
    public SpawnerEntry(@NotNull final EntitySnapshot snapshot, final int spawnWeight, @Nullable final SpawnRule spawnRule, @Nullable final Equipment equipment) {
        Preconditions.checkArgument(snapshot != null, (Object)"Snapshot cannot be null");
        this.snapshot = snapshot;
        this.spawnWeight = spawnWeight;
        this.spawnRule = spawnRule;
        this.equipment = equipment;
    }
    
    @NotNull
    public EntitySnapshot getSnapshot() {
        return this.snapshot;
    }
    
    public void setSnapshot(@NotNull final EntitySnapshot snapshot) {
        Preconditions.checkArgument(snapshot != null, (Object)"Snapshot cannot be null");
        this.snapshot = snapshot;
    }
    
    public int getSpawnWeight() {
        return this.spawnWeight;
    }
    
    public void setSpawnWeight(final int spawnWeight) {
        this.spawnWeight = spawnWeight;
    }
    
    @Nullable
    public SpawnRule getSpawnRule() {
        return (this.spawnRule == null) ? null : this.spawnRule.clone();
    }
    
    public void setSpawnRule(@Nullable final SpawnRule spawnRule) {
        this.spawnRule = spawnRule;
    }
    
    @Nullable
    public Equipment getEquipment() {
        return this.equipment;
    }
    
    public void setEquipment(@Nullable final Equipment equipment) {
        this.equipment = equipment;
    }
    
    public static class Equipment
    {
        private LootTable equipmentLootTable;
        private final Map<EquipmentSlot, Float> dropChances;
        
        public Equipment(@NotNull final LootTable equipmentLootTable, @NotNull final Map<EquipmentSlot, Float> dropChances) {
            Preconditions.checkArgument(equipmentLootTable != null, (Object)"table cannot be null");
            this.equipmentLootTable = equipmentLootTable;
            this.dropChances = dropChances;
        }
        
        public void setEquipmentLootTable(@NotNull final LootTable table) {
            Preconditions.checkArgument(table != null, (Object)"table cannot be null");
            this.equipmentLootTable = table;
        }
        
        @NotNull
        public LootTable getEquipmentLootTable() {
            return this.equipmentLootTable;
        }
        
        @NotNull
        public Map<EquipmentSlot, Float> getDropChances() {
            return this.dropChances;
        }
    }
}
