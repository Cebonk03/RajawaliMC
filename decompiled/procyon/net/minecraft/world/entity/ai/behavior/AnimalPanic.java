// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Predicate;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.tags.TagKey;
import java.util.function.Function;
import net.minecraft.world.entity.PathfinderMob;

public class AnimalPanic<E extends PathfinderMob> extends Behavior<E>
{
    private static final int PANIC_MIN_DURATION = 100;
    private static final int PANIC_MAX_DURATION = 120;
    private static final int PANIC_DISTANCE_HORIZONTAL = 5;
    private static final int PANIC_DISTANCE_VERTICAL = 4;
    private final float speedMultiplier;
    private final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes;
    private final Function<E, Vec3> positionGetter;
    
    public AnimalPanic(final float speedMultiplier) {
        this(speedMultiplier, pathfinderMob -> DamageTypeTags.PANIC_CAUSES, pathfinderMob -> LandRandomPos.getPos(pathfinderMob, 5, 4));
    }
    
    public AnimalPanic(final float speedMultiplier, final int y) {
        this(speedMultiplier, pathfinderMob -> DamageTypeTags.PANIC_CAUSES, pathfinderMob -> AirAndWaterRandomPos.getPos(pathfinderMob, 5, 4, y, pathfinderMob.getViewVector(0.0f).x, pathfinderMob.getViewVector(0.0f).z, 1.5707963705062866));
    }
    
    public AnimalPanic(final float speedMultiplier, final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes) {
        this(speedMultiplier, panicCausingDamageTypes, pathfinderMob -> LandRandomPos.getPos(pathfinderMob, 5, 4));
    }
    
    public AnimalPanic(final float speedMultiplier, final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes, final Function<E, Vec3> positionGetter) {
        super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.REGISTERED, (MemoryModuleType<Boolean>)MemoryModuleType.HURT_BY, MemoryStatus.REGISTERED), 100, 120);
        this.speedMultiplier = speedMultiplier;
        this.panicCausingDamageTypes = panicCausingDamageTypes;
        this.positionGetter = positionGetter;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final E owner) {
        return owner.getBrain().getMemory(MemoryModuleType.HURT_BY).map(damageSource -> damageSource.is(this.panicCausingDamageTypes.apply(owner))).orElse(false) || owner.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final E entity, final long gameTime) {
        return true;
    }
    
    @Override
    protected void start(final ServerLevel level, final E entity, final long gameTime) {
        entity.getBrain().setMemory(MemoryModuleType.IS_PANICKING, true);
        entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        entity.getNavigation().stop();
    }
    
    @Override
    protected void stop(final ServerLevel level, final E entity, final long gameTime) {
        final Brain<?> brain = entity.getBrain();
        brain.eraseMemory(MemoryModuleType.IS_PANICKING);
    }
    
    @Override
    protected void tick(final ServerLevel level, final E owner, final long gameTime) {
        if (owner.getNavigation().isDone()) {
            final Vec3 panicPos = this.getPanicPos(owner, level);
            if (panicPos != null) {
                owner.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(panicPos, this.speedMultiplier, 0));
            }
        }
    }
    
    private Vec3 getPanicPos(final E pathfinder, final ServerLevel level) {
        if (pathfinder.isOnFire()) {
            final Optional<Vec3> optional = this.lookForWater(level, pathfinder).map((Function<? super BlockPos, ? extends Vec3>)Vec3::atBottomCenterOf);
            if (optional.isPresent()) {
                return optional.get();
            }
        }
        return this.positionGetter.apply(pathfinder);
    }
    
    private Optional<BlockPos> lookForWater(final BlockGetter level, final Entity entity) {
        final BlockPos blockPos = entity.blockPosition();
        if (!level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty()) {
            return Optional.empty();
        }
        Predicate<BlockPos> predicate;
        if (Mth.ceil(entity.getBbWidth()) == 2) {
            predicate = (blockPos1 -> BlockPos.squareOutSouthEast(blockPos1).allMatch(blockPos2 -> level.getFluidState(blockPos2).is(FluidTags.WATER)));
        }
        else {
            predicate = (blockPos1 -> level.getFluidState(blockPos1).is(FluidTags.WATER));
        }
        return BlockPos.findClosestMatch(blockPos, 5, 1, predicate);
    }
}
