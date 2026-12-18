/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class AnimalPanic<E extends PathfinderMob>
extends Behavior<E> {
    private static final int PANIC_MIN_DURATION = 100;
    private static final int PANIC_MAX_DURATION = 120;
    private static final int PANIC_DISTANCE_HORIZONTAL = 5;
    private static final int PANIC_DISTANCE_VERTICAL = 4;
    private final float speedMultiplier;
    private final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes;
    private final Function<E, Vec3> positionGetter;
    private static transient /* synthetic */ String oxYKMOjlqH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AnimalPanic(float speedMultiplier) {
        this(speedMultiplier, pathfinderMob -> DamageTypeTags.PANIC_CAUSES, pathfinderMob -> LandRandomPos.getPos(pathfinderMob, 5, 4));
    }

    public AnimalPanic(float speedMultiplier, int y) {
        this(speedMultiplier, pathfinderMob -> DamageTypeTags.PANIC_CAUSES, pathfinderMob -> AirAndWaterRandomPos.getPos(pathfinderMob, 5, 4, y, pathfinderMob.getViewVector((float)0.0f).x, pathfinderMob.getViewVector((float)0.0f).z, 1.5707963705062866));
    }

    public AnimalPanic(float speedMultiplier, Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes) {
        this(speedMultiplier, panicCausingDamageTypes, pathfinderMob -> LandRandomPos.getPos(pathfinderMob, 5, 4));
    }

    public AnimalPanic(float speedMultiplier, Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes, Function<E, Vec3> positionGetter) {
        super(Map.of(MemoryModuleType.IS_PANICKING, MemoryStatus.REGISTERED, MemoryModuleType.HURT_BY, MemoryStatus.REGISTERED), 100, 120);
        this.speedMultiplier = speedMultiplier;
        this.panicCausingDamageTypes = panicCausingDamageTypes;
        this.positionGetter = positionGetter;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        return ((LivingEntity)owner).getBrain().getMemory(MemoryModuleType.HURT_BY).map(damageSource -> damageSource.is(this.panicCausingDamageTypes.apply((PathfinderMob)owner))).orElse(false) != false || ((LivingEntity)owner).getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, E entity, long gameTime) {
        return true;
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        ((LivingEntity)entity).getBrain().setMemory(MemoryModuleType.IS_PANICKING, true);
        ((LivingEntity)entity).getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        ((Mob)entity).getNavigation().stop();
    }

    @Override
    protected void stop(ServerLevel level, E entity, long gameTime) {
        Brain<?> brain = ((LivingEntity)entity).getBrain();
        brain.eraseMemory(MemoryModuleType.IS_PANICKING);
    }

    @Override
    protected void tick(ServerLevel level, E owner, long gameTime) {
        Vec3 panicPos;
        if (((Mob)owner).getNavigation().isDone() && (panicPos = this.getPanicPos(owner, level)) != null) {
            ((LivingEntity)owner).getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(panicPos, this.speedMultiplier, 0));
        }
    }

    private @Nullable Vec3 getPanicPos(E pathfinder, ServerLevel level) {
        Optional<Vec3> optional;
        if (((Entity)pathfinder).isOnFire() && (optional = this.lookForWater(level, (Entity)pathfinder).map(Vec3::atBottomCenterOf)).isPresent()) {
            return optional.get();
        }
        return this.positionGetter.apply(pathfinder);
    }

    private Optional<BlockPos> lookForWater(BlockGetter level, Entity entity) {
        BlockPos blockPos = entity.blockPosition();
        if (!level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty()) {
            return Optional.empty();
        }
        Predicate<BlockPos> predicate = Mth.ceil(entity.getBbWidth()) == 2 ? blockPos1 -> BlockPos.squareOutSouthEast(blockPos1).allMatch(blockPos2 -> level.getFluidState((BlockPos)blockPos2).is(FluidTags.WATER)) : blockPos1 -> level.getFluidState((BlockPos)blockPos1).is(FluidTags.WATER);
        return BlockPos.findClosestMatch(blockPos, 5, 1, predicate);
    }
}

