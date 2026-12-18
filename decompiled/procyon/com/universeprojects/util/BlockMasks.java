// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockMasks
{
    public static final int WALL_TAG = 1;
    public static final int FENCE_TAG = 2;
    public static final int CLIMBABLE_TAG = 4;
    public static final int POWDER_SNOW_CL = 8;
    public static final int FENCE_GATE_CL = 16;
    public static final int TRAP_DOOR_CL = 32;
    public static final int WATER = 64;
    public static final int LAVA = 128;
    public static final int FLUID = 192;
    public static final int IS_STATE_CLIMBABLE = 12;
    
    public static int init(final BlockState state) {
        int i = 0;
        i |= (state.is(BlockTags.WALLS) ? 1 : 0);
        i |= (state.is(BlockTags.FENCES) ? 2 : 0);
        i |= (state.is(BlockTags.CLIMBABLE) ? 4 : 0);
        i |= ((state.getBlock() instanceof PowderSnowBlock) ? 8 : 0);
        i |= ((state.getBlock() instanceof FenceGateBlock) ? 16 : 0);
        i |= ((state.getBlock() instanceof TrapDoorBlock) ? 32 : 0);
        i |= (state.getFluidState().is(FluidTags.WATER) ? 64 : 0);
        i |= (state.getFluidState().is(FluidTags.LAVA) ? 128 : 0);
        return i;
    }
}
