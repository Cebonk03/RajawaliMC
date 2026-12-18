// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.Direction;
import com.mojang.serialization.MapCodec;

public class BuddingAmethystBlock extends AmethystBlock
{
    public static final MapCodec<BuddingAmethystBlock> CODEC;
    public static final int GROWTH_CHANCE = 5;
    private static final Direction[] DIRECTIONS;
    
    @Override
    public MapCodec<BuddingAmethystBlock> codec() {
        return BuddingAmethystBlock.CODEC;
    }
    
    public BuddingAmethystBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(5) == 0) {
            final Direction direction = BuddingAmethystBlock.DIRECTIONS[random.nextInt(BuddingAmethystBlock.DIRECTIONS.length)];
            final BlockPos blockPos = pos.relative(direction);
            final BlockState blockState = level.getBlockState(blockPos);
            Block block = null;
            if (canClusterGrowAtState(blockState)) {
                block = Blocks.SMALL_AMETHYST_BUD;
            }
            else if (blockState.is(Blocks.SMALL_AMETHYST_BUD) && blockState.getValue(AmethystClusterBlock.FACING) == direction) {
                block = Blocks.MEDIUM_AMETHYST_BUD;
            }
            else if (blockState.is(Blocks.MEDIUM_AMETHYST_BUD) && blockState.getValue(AmethystClusterBlock.FACING) == direction) {
                block = Blocks.LARGE_AMETHYST_BUD;
            }
            else if (blockState.is(Blocks.LARGE_AMETHYST_BUD) && blockState.getValue(AmethystClusterBlock.FACING) == direction) {
                block = Blocks.AMETHYST_CLUSTER;
            }
            if (block != null) {
                final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)block.defaultBlockState()).setValue(AmethystClusterBlock.FACING, direction)).setValue((Property<Comparable>)AmethystClusterBlock.WATERLOGGED, blockState.getFluidState().getType() == Fluids.WATER);
                if (block == Blocks.SMALL_AMETHYST_BUD) {
                    CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, blockState2, 3);
                }
                else {
                    CraftEventFactory.handleBlockGrowEvent(level, blockPos, blockState2, 3);
                }
            }
        }
    }
    
    public static boolean canClusterGrowAtState(final BlockState state) {
        return state.isAir() || (state.is(Blocks.WATER) && state.getFluidState().getAmount() == 8);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BuddingAmethystBlock::new);
        DIRECTIONS = Direction.VALUES;
    }
}
