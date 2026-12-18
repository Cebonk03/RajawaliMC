// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.util.Mth;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.entity.EntityType;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class FrogspawnBlock extends Block
{
    public static final MapCodec<FrogspawnBlock> CODEC;
    private static final int MIN_TADPOLES_SPAWN = 2;
    private static final int MAX_TADPOLES_SPAWN = 5;
    private static final int DEFAULT_MIN_HATCH_TICK_DELAY = 3600;
    private static final int DEFAULT_MAX_HATCH_TICK_DELAY = 12000;
    private static final VoxelShape SHAPE;
    private static int minHatchTickDelay;
    private static int maxHatchTickDelay;
    
    public MapCodec<FrogspawnBlock> codec() {
        return FrogspawnBlock.CODEC;
    }
    
    public FrogspawnBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return FrogspawnBlock.SHAPE;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return mayPlaceOn(level, pos.below());
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        level.scheduleTick(pos, this, getFrogspawnHatchDelay(level.getRandom()));
    }
    
    private static int getFrogspawnHatchDelay(final RandomSource random) {
        return random.nextInt(FrogspawnBlock.minHatchTickDelay, FrogspawnBlock.maxHatchTickDelay);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return this.canSurvive(state, level, pos) ? super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random) : Blocks.AIR.defaultBlockState();
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!this.canSurvive(state, level, pos)) {
            this.destroyBlock(level, pos);
        }
        else {
            this.hatchFrogspawn(level, pos, random);
        }
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (entity.getType().equals(EntityType.FALLING_BLOCK)) {
            this.destroyBlock(level, pos);
        }
    }
    
    private static boolean mayPlaceOn(final BlockGetter level, final BlockPos pos) {
        final FluidState fluidState = level.getFluidState(pos);
        final FluidState fluidState2 = level.getFluidState(pos.above());
        return fluidState.getType() == Fluids.WATER && fluidState2.getType() == Fluids.EMPTY;
    }
    
    private void hatchFrogspawn(final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.AIR.defaultBlockState()).isCancelled()) {
            return;
        }
        this.destroyBlock(level, pos);
        level.playSound(null, pos, SoundEvents.FROGSPAWN_HATCH, SoundSource.BLOCKS, 1.0f, 1.0f);
        this.spawnTadpoles(level, pos, random);
    }
    
    private void destroyBlock(final Level level, final BlockPos pos) {
        level.destroyBlock(pos, false);
    }
    
    private void spawnTadpoles(final ServerLevel level, final BlockPos pos, final RandomSource random) {
        for (int randomInt = random.nextInt(2, 6), i = 1; i <= randomInt; ++i) {
            final Tadpole tadpole = EntityType.TADPOLE.create(level, EntitySpawnReason.BREEDING);
            if (tadpole != null) {
                final double d = pos.getX() + this.getRandomTadpolePositionOffset(random);
                final double d2 = pos.getZ() + this.getRandomTadpolePositionOffset(random);
                final int randomInt2 = random.nextInt(1, 361);
                tadpole.snapTo(d, pos.getY() - 0.5, d2, (float)randomInt2, 0.0f);
                tadpole.setPersistenceRequired();
                level.addFreshEntity(tadpole, CreatureSpawnEvent.SpawnReason.EGG);
            }
        }
    }
    
    private double getRandomTadpolePositionOffset(final RandomSource random) {
        final double d = 0.20000000298023224;
        return Mth.clamp(random.nextDouble(), 0.20000000298023224, 0.7999999970197678);
    }
    
    @VisibleForTesting
    public static void setHatchDelay(final int minHatchDelay, final int maxHatchDelay) {
        FrogspawnBlock.minHatchTickDelay = minHatchDelay;
        FrogspawnBlock.maxHatchTickDelay = maxHatchDelay;
    }
    
    @VisibleForTesting
    public static void setDefaultHatchDelay() {
        FrogspawnBlock.minHatchTickDelay = 3600;
        FrogspawnBlock.maxHatchTickDelay = 12000;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(FrogspawnBlock::new);
        SHAPE = Block.column(16.0, 0.0, 1.5);
        FrogspawnBlock.minHatchTickDelay = 3600;
        FrogspawnBlock.maxHatchTickDelay = 12000;
    }
}
