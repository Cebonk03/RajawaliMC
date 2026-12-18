// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class NetherVines
{
    private static final double BONEMEAL_GROW_PROBABILITY_DECREASE_RATE = 0.826;
    public static final double GROW_PER_TICK_PROBABILITY = 0.1;
    
    public static boolean isValidGrowthState(final BlockState state) {
        return state.isAir();
    }
    
    public static int getBlocksToGrowWhenBonemealed(final RandomSource random) {
        double d;
        int i;
        for (d = 1.0, i = 0; random.nextDouble() < d; d *= 0.826, ++i) {}
        return i;
    }
}
