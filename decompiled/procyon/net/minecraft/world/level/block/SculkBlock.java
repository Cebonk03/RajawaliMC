// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class SculkBlock extends DropExperienceBlock implements SculkBehaviour
{
    public static final MapCodec<SculkBlock> CODEC;
    
    @Override
    public MapCodec<SculkBlock> codec() {
        return SculkBlock.CODEC;
    }
    
    public SculkBlock(final Properties properties) {
        super(ConstantInt.of(1), properties);
    }
    
    @Override
    public int attemptUseCharge(final SculkSpreader.ChargeCursor cursor, final LevelAccessor level, final BlockPos pos, final RandomSource random, final SculkSpreader spreader, final boolean shouldConvertBlocks) {
        final int charge = cursor.getCharge();
        if (charge == 0 || random.nextInt(spreader.chargeDecayRate()) != 0) {
            return charge;
        }
        final BlockPos pos2 = cursor.getPos();
        final boolean flag = pos2.closerThan(pos, spreader.noGrowthRadius());
        if (!flag && canPlaceGrowth(level, pos2)) {
            final int growthSpawnCost = spreader.growthSpawnCost();
            if (random.nextInt(growthSpawnCost) < charge) {
                final BlockPos blockPos = pos2.above();
                final BlockState randomGrowthState = this.getRandomGrowthState(level, blockPos, random, spreader.isWorldGeneration());
                if (CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, randomGrowthState, 3)) {
                    level.playSound(null, pos2, randomGrowthState.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0f, 1.0f);
                }
            }
            return Math.max(0, charge - growthSpawnCost);
        }
        return (random.nextInt(spreader.additionalDecayRate()) != 0) ? charge : (charge - (flag ? 1 : getDecayPenalty(spreader, pos2, pos, charge)));
    }
    
    private static int getDecayPenalty(final SculkSpreader spreader, final BlockPos cursorPos, final BlockPos rootPos, final int charge) {
        final int noGrowthRadius = spreader.noGrowthRadius();
        final float squared = Mth.square((float)Math.sqrt(cursorPos.distSqr(rootPos)) - noGrowthRadius);
        final int squared2 = Mth.square(24 - noGrowthRadius);
        final float min = Math.min(1.0f, squared / squared2);
        return Math.max(1, (int)(charge * min * 0.5f));
    }
    
    private BlockState getRandomGrowthState(final LevelAccessor level, final BlockPos pos, final RandomSource random, final boolean isWorldGeneration) {
        BlockState blockState;
        if (random.nextInt(11) == 0) {
            blockState = ((StateHolder<O, BlockState>)Blocks.SCULK_SHRIEKER.defaultBlockState()).setValue((Property<Comparable>)SculkShriekerBlock.CAN_SUMMON, isWorldGeneration);
        }
        else {
            blockState = Blocks.SCULK_SENSOR.defaultBlockState();
        }
        return (blockState.hasProperty(BlockStateProperties.WATERLOGGED) && !level.getFluidState(pos).isEmpty()) ? ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, true) : blockState;
    }
    
    private static boolean canPlaceGrowth(final LevelAccessor level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos.above());
        if (blockState.isAir() || (blockState.is(Blocks.WATER) && blockState.getFluidState().is(Fluids.WATER))) {
            int i = 0;
            for (final BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 2, 4))) {
                final BlockState blockState2 = level.getBlockState(blockPos);
                if (blockState2.is(Blocks.SCULK_SENSOR) || blockState2.is(Blocks.SCULK_SHRIEKER)) {
                    ++i;
                }
                if (i > 2) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    @Override
    public boolean canChangeBlockStateOnSpread() {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SculkBlock::new);
    }
}
