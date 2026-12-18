/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.state.BlockState;

public class HangingSignItem
extends SignItem {
    private static transient /* synthetic */ String jaAtEPpUod = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public HangingSignItem(Block block, Block wallBlock, Item.Properties properties) {
        super(properties, block, wallBlock, Direction.UP);
    }

    @Override
    protected boolean canPlace(LevelReader level, BlockState state, BlockPos pos) {
        WallHangingSignBlock wallHangingSignBlock;
        Block block = state.getBlock();
        return (!(block instanceof WallHangingSignBlock) || (wallHangingSignBlock = (WallHangingSignBlock)block).canPlace(state, level, pos)) && super.canPlace(level, state, pos);
    }
}

