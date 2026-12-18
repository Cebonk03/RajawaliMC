/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

final class BlockEntityType$$Lambda
implements BlockEntityType.BlockEntitySupplier {
    private static transient /* synthetic */ String RLqzgEOGCw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockEntityType$$Lambda() {
    }

    public BlockEntity create(BlockPos blockPos, BlockState blockState) {
        return new CopperGolemStatueBlockEntity(blockPos, blockState);
    }
}

