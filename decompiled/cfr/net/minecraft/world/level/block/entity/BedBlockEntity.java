/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class BedBlockEntity
extends BlockEntity {
    public final DyeColor color;
    private static transient /* synthetic */ String TaHYfFsmHb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BedBlockEntity(BlockPos pos, BlockState blockState) {
        this(pos, blockState, ((BedBlock)blockState.getBlock()).getColor());
    }

    public BedBlockEntity(BlockPos pos, BlockState blockState, DyeColor color) {
        super(BlockEntityType.BED, pos, blockState);
        this.color = color;
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public DyeColor getColor() {
        return this.color;
    }
}

