// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.modifiers.stable.impl;

import net.minecraft.core.IdMapper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import com.universeprojects.registry.modifiers.IRegistryModifier;

public final class BlockStateModifier implements IRegistryModifier
{
    private int initialBlockStateCount;
    
    @Override
    public void bootStrap() {
        final IdMapper<BlockState> blockStateIdMapper = Block.BLOCK_STATE_REGISTRY;
        final int len = blockStateIdMapper.size();
        this.initialBlockStateCount = 0;
        while (this.initialBlockStateCount < len) {
            final BlockState blockState = blockStateIdMapper.byId(this.initialBlockStateCount);
            if (blockState.cachedCraftBlockData == null) {
                blockState.cachedCraftBlockData = CraftBlockData.MAP.getOrDefault(blockState.getBlock().getClass(), CraftBlockData::new);
            }
            final Block block = blockState.getBlock();
            if (block instanceof LiquidBlockContainer || (!blockState.blocksMotion() && !(block instanceof DoorBlock) && !blockState.is(BlockTags.SIGNS) && !blockState.is(Blocks.LADDER) && !blockState.is(Blocks.SUGAR_CANE) && !blockState.is(Blocks.BUBBLE_COLUMN) && !blockState.is(Blocks.NETHER_PORTAL) && !blockState.is(Blocks.END_PORTAL) && !blockState.is(Blocks.END_GATEWAY) && !blockState.is(Blocks.STRUCTURE_VOID))) {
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
