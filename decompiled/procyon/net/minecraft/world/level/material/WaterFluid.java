// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.material;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.sounds.SoundEvent;
import java.util.Optional;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;

public abstract class WaterFluid extends FlowingFluid
{
    @Override
    public Fluid getFlowing() {
        return Fluids.FLOWING_WATER;
    }
    
    @Override
    public Fluid getSource() {
        return Fluids.WATER;
    }
    
    @Override
    public Item getBucket() {
        return Items.WATER_BUCKET;
    }
    
    public void animateTick(final Level level, final BlockPos pos, final FluidState state, final RandomSource random) {
        if (!state.isSource() && !state.getValue((Property<Boolean>)FlowingFluid.FALLING)) {
            if (random.nextInt(64) == 0) {
                level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.WATER_AMBIENT, SoundSource.AMBIENT, random.nextFloat() * 0.25f + 0.75f, random.nextFloat() + 0.5f, false);
            }
        }
        else if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.UNDERWATER, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
        }
    }
    
    public ParticleOptions getDripParticle() {
        return ParticleTypes.DRIPPING_WATER;
    }
    
    @Override
    protected boolean canConvertToSource(final ServerLevel level) {
        return level.getGameRules().get(GameRules.WATER_SOURCE_CONVERSION);
    }
    
    @Override
    protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state, final BlockPos source) {
        final BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity, source);
    }
    
    @Override
    protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state) {
        final BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
    }
    
    @Override
    protected void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier) {
        effectApplier.apply(InsideBlockEffectType.EXTINGUISH);
    }
    
    public int getSlopeFindDistance(final LevelReader level) {
        return 4;
    }
    
    public BlockState createLegacyBlock(final FluidState state) {
        return ((StateHolder<O, BlockState>)Blocks.WATER.defaultBlockState()).setValue((Property<Comparable>)LiquidBlock.LEVEL, FlowingFluid.getLegacyLevel(state));
    }
    
    @Override
    public boolean isSame(final Fluid fluid) {
        return fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER;
    }
    
    public int getDropOff(final LevelReader level) {
        return 1;
    }
    
    @Override
    public int getTickDelay(final LevelReader level) {
        return 5;
    }
    
    public boolean canBeReplacedWith(final FluidState fluidState, final BlockGetter level, final BlockPos pos, final Fluid fluid, final Direction direction) {
        return direction == Direction.DOWN && !fluid.is(FluidTags.WATER);
    }
    
    @Override
    protected float getExplosionResistance() {
        return Blocks.WATER.getExplosionResistance();
    }
    
    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL);
    }
    
    public static class Flowing extends WaterFluid
    {
        @Override
        protected void createFluidStateDefinition(final StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(FlowingFluid.LEVEL);
        }
        
        @Override
        public int getAmount(final FluidState state) {
            return state.getValue((Property<Integer>)FlowingFluid.LEVEL);
        }
        
        @Override
        public boolean isSource(final FluidState state) {
            return false;
        }
    }
    
    public static class Source extends WaterFluid
    {
        @Override
        public int getAmount(final FluidState state) {
            return 8;
        }
        
        @Override
        public boolean isSource(final FluidState state) {
            return true;
        }
    }
}
