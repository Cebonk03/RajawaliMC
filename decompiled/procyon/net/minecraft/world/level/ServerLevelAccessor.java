// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public interface ServerLevelAccessor extends LevelAccessor
{
    ServerLevel getLevel();
    
    DifficultyInstance getCurrentDifficultyAt(final BlockPos p0);
    
    default void addFreshEntityWithPassengers(final Entity entity) {
        this.addFreshEntityWithPassengers(entity, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    default void addFreshEntityWithPassengers(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        entity.getSelfAndPassengers().forEach(e -> this.addFreshEntity(e, reason));
    }
    
    default ServerLevel getMinecraftWorld() {
        return this.getLevel();
    }
}
