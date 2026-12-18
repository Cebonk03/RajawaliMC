/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.LevelReader;

final class SpawnPlacementTypes$$Lambda
implements SpawnPlacementType {
    private static transient /* synthetic */ String coYHIHMKzC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SpawnPlacementTypes$$Lambda() {
    }

    public boolean isSpawnPositionOk(LevelReader levelReader, BlockPos blockPos, EntityType entityType) {
        return SpawnPlacementTypes.lambda$static$2(levelReader, blockPos, entityType);
    }
}

