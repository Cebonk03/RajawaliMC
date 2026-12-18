/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import net.minecraft.core.IdMapper;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

public final class BlockStateModifier
implements IRegistryModifier {
    private int initialBlockStateCount;
    private static transient /* synthetic */ String qaYsjmJvyu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void bootStrap() {
        IdMapper<BlockState> blockStateIdMapper = Block.BLOCK_STATE_REGISTRY;
        int len = blockStateIdMapper.size();
        this.initialBlockStateCount = 0;
        while (this.initialBlockStateCount < len) {
            Block block;
            BlockState blockState = blockStateIdMapper.byId(this.initialBlockStateCount);
            if (blockState.cachedCraftBlockData == null) {
                blockState.cachedCraftBlockData = CraftBlockData.MAP.getOrDefault(blockState.getBlock().getClass(), CraftBlockData::new);
            }
            if (!(!((block = blockState.getBlock()) instanceof LiquidBlockContainer) && (blockState.blocksMotion() || block instanceof DoorBlock || blockState.is(BlockTags.SIGNS) || blockState.is(Blocks.LADDER) || blockState.is(Blocks.SUGAR_CANE) || blockState.is(Blocks.BUBBLE_COLUMN) || blockState.is(Blocks.NETHER_PORTAL) || blockState.is(Blocks.END_PORTAL) || blockState.is(Blocks.END_GATEWAY) || blockState.is(Blocks.STRUCTURE_VOID)))) {
                blockState.canHoldFluid = true;
            }
            ++this.initialBlockStateCount;
        }
    }

    @Override
    public boolean reloadConditions() {
        return this.initialBlockStateCount != Block.BLOCK_STATE_REGISTRY.size();
    }
}

