/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.event.entity.CreatureSpawnEvent;

public interface ServerLevelAccessor
extends LevelAccessor {
    public ServerLevel getLevel();

    public DifficultyInstance getCurrentDifficultyAt(BlockPos var1);

    default public void addFreshEntityWithPassengers(Entity entity) {
        this.addFreshEntityWithPassengers(entity, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }

    default public void addFreshEntityWithPassengers(Entity entity, CreatureSpawnEvent.SpawnReason reason) {
        entity.getSelfAndPassengers().forEach(e -> this.addFreshEntity((Entity)e, reason));
    }

    @Override
    default public ServerLevel getMinecraftWorld() {
        return this.getLevel();
    }
}

