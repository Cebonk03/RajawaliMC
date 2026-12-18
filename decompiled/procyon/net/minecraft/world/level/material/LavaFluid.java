// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.material;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.sounds.SoundEvent;
import java.util.Optional;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;

public abstract class LavaFluid extends FlowingFluid
{
    public static final float MIN_LEVEL_CUTOFF = 0.44444445f;
    
    @Override
    public Fluid getFlowing() {
        return Fluids.FLOWING_LAVA;
    }
    
    @Override
    public Fluid getSource() {
        return Fluids.LAVA;
    }
    
    @Override
    public Item getBucket() {
        return Items.LAVA_BUCKET;
    }
    
    public void animateTick(final Level level, final BlockPos pos, final FluidState state, final RandomSource random) {
        final BlockPos blockPos = pos.above();
        if (level.getBlockState(blockPos).isAir() && !level.getBlockState(blockPos).isSolidRender()) {
            if (random.nextInt(100) == 0) {
                final double d = pos.getX() + random.nextDouble();
                final double d2 = pos.getY() + 1.0;
                final double d3 = pos.getZ() + random.nextDouble();
                level.addParticle(ParticleTypes.LAVA, d, d2, d3, 0.0, 0.0, 0.0);
                level.playLocalSound(d, d2, d3, SoundEvents.LAVA_POP, SoundSource.AMBIENT, 0.2f + random.nextFloat() * 0.2f, 0.9f + random.nextFloat() * 0.15f, false);
            }
            if (random.nextInt(200) == 0) {
                level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.LAVA_AMBIENT, SoundSource.AMBIENT, 0.2f + random.nextFloat() * 0.2f, 0.9f + random.nextFloat() * 0.15f, false);
            }
        }
    }
    
    public void randomTick(final ServerLevel level, final BlockPos pos, final FluidState state, final RandomSource random) {
        if (!UniverseConfig.disableLavaCatchesBlocksOnFire && level.canSpreadFireAround(pos)) {
            final int randomInt = random.nextInt(3);
            if (randomInt > 0) {
                BlockPos blockPos = pos;
                for (int i = 0; i < randomInt; ++i) {
                    blockPos = blockPos.offset(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
                    final BlockState blockState = level.getBlockStateIfLoaded(blockPos);
                    if (blockState == null) {
                        return;
                    }
                    if (blockState.isAir()) {
                        if (this.hasFlammableNeighbours(level, blockPos)) {
                            if (blockState.is(Blocks.FIRE) || !CraftEventFactory.callBlockIgniteEvent(level, blockPos, pos).isCancelled()) {
                                level.setBlockAndUpdate(blockPos, BaseFireBlock.getState(level, blockPos));
                                return;
                            }
                        }
                    }
                    else if (blockState.blocksMotion()) {
                        return;
                    }
                }
            }
            else {
                for (int i2 = 0; i2 < 3; ++i2) {
                    final BlockPos blockPos2 = pos.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                    if (!level.isLoaded(blockPos2)) {
                        return;
                    }
                    final BlockPos up = blockPos2.above();
                    final BlockState blockState2 = level.getBlockState(up);
                    if (blockState2.isAir() && this.isFlammable(level, blockPos2)) {
                        if (blockState2.is(Blocks.FIRE) || !CraftEventFactory.callBlockIgniteEvent(level, up, pos).isCancelled()) {
                            level.setBlockAndUpdate(up, BaseFireBlock.getState(level, blockPos2));
                        }
                    }
                }
            }
        }
    }
    
    @Override
    protected void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier) {
        final BlockPos savedPos = pos.immutable();
        effectApplier.apply(InsideBlockEffectType.CLEAR_FREEZE);
        effectApplier.apply(InsideBlockEffectType.LAVA_IGNITE);
        effectApplier.runAfter(InsideBlockEffectType.LAVA_IGNITE, ignitedEntity -> ignitedEntity.lavaHurt(savedPos));
    }
    
    private boolean hasFlammableNeighbours(final LevelReader level, final BlockPos pos) {
        for (final Direction direction : Direction.VALUES) {
            if (this.isFlammable(level, pos.relative(direction))) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isFlammable(final LevelReader level, final BlockPos pos) {
        return (!level.isInsideBuildHeight(pos.getY()) || level.hasChunkAt(pos)) && level.getBlockState(pos).ignitedByLava();
    }
    
    public ParticleOptions getDripParticle() {
        return ParticleTypes.DRIPPING_LAVA;
    }
    
    @Override
    protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state) {
        this.fizz(level, pos);
    }
    
    public int getSlopeFindDistance(final LevelReader level) {
        return isFastLava(level) ? 4 : 2;
    }
    
    public BlockState createLegacyBlock(final FluidState state) {
        return ((StateHolder<O, BlockState>)Blocks.LAVA.defaultBlockState()).setValue((Property<Comparable>)LiquidBlock.LEVEL, FlowingFluid.getLegacyLevel(state));
    }
    
    @Override
    public boolean isSame(final Fluid fluid) {
        return fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA;
    }
    
    public int getDropOff(final LevelReader level) {
        return isFastLava(level) ? 1 : 2;
    }
    
    public boolean canBeReplacedWith(final FluidState fluidState, final BlockGetter level, final BlockPos pos, final Fluid fluid, final Direction direction) {
        return fluidState.getHeight(level, pos) >= 0.44444445f && fluid.is(FluidTags.WATER);
    }
    
    @Override
    public int getTickDelay(final LevelReader level) {
        return isFastLava(level) ? 10 : 30;
    }
    
    public int getSpreadDelay(final Level level, final BlockPos pos, final FluidState currentState, final FluidState newState) {
        int tickDelay = this.getTickDelay(level);
        if (!currentState.isEmpty() && !newState.isEmpty() && !currentState.getValue((Property<Boolean>)FlowingFluid.FALLING) && !newState.getValue((Property<Boolean>)FlowingFluid.FALLING) && newState.getHeight(level, pos) > currentState.getHeight(level, pos) && level.getRandom().nextInt(4) != 0) {
            tickDelay *= 4;
        }
        return tickDelay;
    }
    
    private void fizz(final LevelAccessor level, final BlockPos pos) {
        level.levelEvent(1501, pos, 0);
    }
    
    @Override
    protected boolean canConvertToSource(final ServerLevel level) {
        return level.getGameRules().get(GameRules.LAVA_SOURCE_CONVERSION);
    }
    
    @Override
    protected void spreadTo(final LevelAccessor level, final BlockPos pos, final BlockState state, final Direction direction, final FluidState fluidState) {
        if (direction != Direction.DOWN || !this.is(FluidTags.LAVA) || !level.getFluidState(pos).is(FluidTags.WATER)) {
            super.spreadTo(level, pos, state, direction, fluidState);
            return;
        }
        if (state.getBlock() instanceof LiquidBlock && !CraftEventFactory.handleBlockFormEvent(level.getMinecraftWorld(), pos, Blocks.STONE.defaultBlockState(), 3)) {
            return;
        }
        this.fizz(level, pos);
    }
    
    @Override
    protected boolean isRandomlyTicking() {
        return true;
    }
    
    @Override
    protected float getExplosionResistance() {
        return Blocks.LAVA.getExplosionResistance();
    }
    
    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL_LAVA);
    }
    
    private static boolean isFastLava(final LevelReader level) {
        return level.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA);
    }
    
    public static class Flowing extends LavaFluid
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
    
    public static class Source extends LavaFluid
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
