// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.spawner;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.EquipmentTable;
import java.util.function.Function;
import java.util.Optional;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.level.SpawnData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BaseSpawner;
import org.slf4j.Logger;
import org.bukkit.spawner.Spawner;

public interface PaperSharedSpawnerLogic extends Spawner
{
    public static final Logger LOGGER = LogUtils.getLogger();
    
    net.minecraft.world.level.BaseSpawner getSpawner();
    
    Level getInternalWorld();
    
    RegistryAccess getRegistryAccess();
    
    BlockPos getInternalPosition();
    
    default boolean isActivated() {
        return this.getSpawner().isNearPlayer(this.getInternalWorld(), this.getInternalPosition());
    }
    
    default void resetTimer() {
        this.getSpawner().delay(this.getInternalWorld(), this.getInternalPosition());
    }
    
    default void setNextSpawnData(final SpawnData spawnData) {
        this.getSpawner().setNextSpawnData(this.getInternalWorld(), this.getInternalPosition(), spawnData);
    }
    
    default void setSpawnedItem(final ItemStack itemStack) {
        Preconditions.checkArgument(itemStack != null && !itemStack.getType().isAir(), (Object)"spawners cannot spawn air");
        final net.minecraft.world.item.ItemStack item = CraftItemStack.asNMSCopy(itemStack);
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(() -> this.getSpawner().toString(), PaperSharedSpawnerLogic.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, this.getInternalWorld().registryAccess());
            tagValueOutput.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.ITEM).toString());
            tagValueOutput.store("Item", net.minecraft.world.item.ItemStack.CODEC, item);
            this.setNextSpawnData(new SpawnData(tagValueOutput.buildResult(), Optional.empty(), Optional.ofNullable(this.getSpawner().nextSpawnData).flatMap((Function<? super SpawnData, ? extends Optional<? extends EquipmentTable>>)SpawnData::equipment)));
        }
    }
}
