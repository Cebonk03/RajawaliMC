// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.util.RandomSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class FurnaceBlock extends AbstractFurnaceBlock
{
    public static final MapCodec<FurnaceBlock> CODEC;
    
    public MapCodec<FurnaceBlock> codec() {
        return FurnaceBlock.CODEC;
    }
    
    protected FurnaceBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new FurnaceBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return AbstractFurnaceBlock.createFurnaceTicker(level, blockEntityType, BlockEntityType.FURNACE);
    }
    
    @Override
    protected void openContainer(final Level level, final BlockPos pos, final Player player) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof FurnaceBlockEntity && player.openMenu((MenuProvider)blockEntity).isPresent()) {
            player.awardStat(Stats.INTERACT_WITH_FURNACE);
        }
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)AbstractFurnaceBlock.LIT)) {
            final double d = pos.getX() + 0.5;
            final double d2 = pos.getY();
            final double d3 = pos.getZ() + 0.5;
            if (random.nextDouble() < 0.1) {
                level.playLocalSound(d, d2, d3, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0f, 1.0f, false);
            }
            final Direction direction = state.getValue(AbstractFurnaceBlock.FACING);
            final Direction.Axis axis = direction.getAxis();
            final double d4 = 0.52;
            final double d5 = random.nextDouble() * 0.6 - 0.3;
            final double d6 = (axis == Direction.Axis.X) ? (direction.getStepX() * 0.52) : d5;
            final double d7 = random.nextDouble() * 6.0 / 16.0;
            final double d8 = (axis == Direction.Axis.Z) ? (direction.getStepZ() * 0.52) : d5;
            level.addParticle(ParticleTypes.SMOKE, d + d6, d2 + d7, d3 + d8, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, d + d6, d2 + d7, d3 + d8, 0.0, 0.0, 0.0);
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(FurnaceBlock::new);
    }
}
