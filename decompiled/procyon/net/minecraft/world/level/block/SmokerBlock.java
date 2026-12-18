// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class SmokerBlock extends AbstractFurnaceBlock
{
    public static final MapCodec<SmokerBlock> CODEC;
    
    public MapCodec<SmokerBlock> codec() {
        return SmokerBlock.CODEC;
    }
    
    protected SmokerBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new SmokerBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return AbstractFurnaceBlock.createFurnaceTicker(level, blockEntityType, BlockEntityType.SMOKER);
    }
    
    @Override
    protected void openContainer(final Level level, final BlockPos pos, final Player player) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final SmokerBlockEntity smoker) {
            if (player.openMenu(smoker).isPresent()) {
                player.awardStat(Stats.INTERACT_WITH_SMOKER);
            }
        }
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)AbstractFurnaceBlock.LIT)) {
            final double d = pos.getX() + 0.5;
            final double d2 = pos.getY();
            final double d3 = pos.getZ() + 0.5;
            if (random.nextDouble() < 0.1) {
                level.playLocalSound(d, d2, d3, SoundEvents.SMOKER_SMOKE, SoundSource.BLOCKS, 1.0f, 1.0f, false);
            }
            level.addParticle(ParticleTypes.SMOKE, d, d2 + 1.1, d3, 0.0, 0.0, 0.0);
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SmokerBlock::new);
    }
}
