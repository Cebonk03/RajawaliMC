// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.breeze;

import java.util.Collection;
import com.google.common.collect.Lists;
import java.util.Iterator;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.LongJumpUtil;
import net.minecraft.util.Util;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.Position;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.server.level.ServerLevel;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.LivingEntity;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.ai.behavior.Behavior;

public class LongJump extends Behavior<Breeze>
{
    private static final int REQUIRED_AIR_BLOCKS_ABOVE = 4;
    private static final int JUMP_COOLDOWN_TICKS = 10;
    private static final int JUMP_COOLDOWN_WHEN_HURT_TICKS = 2;
    private static final int INHALING_DURATION_TICKS;
    private static final float DEFAULT_FOLLOW_RANGE = 24.0f;
    private static final float DEFAULT_MAX_JUMP_VELOCITY = 1.4f;
    private static final float MAX_JUMP_VELOCITY_MULTIPLIER = 0.058333334f;
    private static final ObjectArrayList<Integer> ALLOWED_ANGLES;
    
    @VisibleForTesting
    public LongJump() {
        super(Map.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_JUMP_COOLDOWN, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_JUMP_INHALING, MemoryStatus.REGISTERED, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_JUMP_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_SHOOT, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_LEAVING_WATER, MemoryStatus.REGISTERED), 200);
    }
    
    public static boolean canRun(final ServerLevel level, final Breeze breeze) {
        if (!breeze.onGround() && !breeze.isInWater()) {
            return false;
        }
        if (Swim.shouldSwim(breeze)) {
            return false;
        }
        if (breeze.getBrain().checkMemory(MemoryModuleType.BREEZE_JUMP_TARGET, MemoryStatus.VALUE_PRESENT)) {
            return true;
        }
        final LivingEntity livingEntity = breeze.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
        if (livingEntity == null) {
            return false;
        }
        if (outOfAggroRange(breeze, livingEntity)) {
            breeze.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            return false;
        }
        if (tooCloseForJump(breeze, livingEntity)) {
            return false;
        }
        if (!canJumpFromCurrentPosition(level, breeze)) {
            return false;
        }
        final BlockPos blockPos = snapToSurface(breeze, BreezeUtil.randomPointBehindTarget(livingEntity, breeze.getRandom()));
        if (blockPos == null) {
            return false;
        }
        final BlockState blockState = level.getBlockState(blockPos.below());
        if (breeze.getType().isBlockDangerous(blockState)) {
            return false;
        }
        if (!BreezeUtil.hasLineOfSight(breeze, blockPos.getCenter()) && !BreezeUtil.hasLineOfSight(breeze, blockPos.above(4).getCenter())) {
            return false;
        }
        breeze.getBrain().setMemory(MemoryModuleType.BREEZE_JUMP_TARGET, blockPos);
        return true;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Breeze owner) {
        return canRun(level, owner);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Breeze entity, final long gameTime) {
        return entity.getPose() != Pose.STANDING && !entity.getBrain().hasMemoryValue(MemoryModuleType.BREEZE_JUMP_COOLDOWN);
    }
    
    @Override
    protected void start(final ServerLevel level, final Breeze entity, final long gameTime) {
        if (entity.getBrain().checkMemory(MemoryModuleType.BREEZE_JUMP_INHALING, MemoryStatus.VALUE_ABSENT)) {
            entity.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_JUMP_INHALING, Unit.INSTANCE, LongJump.INHALING_DURATION_TICKS);
        }
        entity.setPose(Pose.INHALING);
        level.playSound(null, entity, SoundEvents.BREEZE_CHARGE, SoundSource.HOSTILE, 1.0f, 1.0f);
        entity.getBrain().getMemory(MemoryModuleType.BREEZE_JUMP_TARGET).ifPresent(blockPos -> entity.lookAt(EntityAnchorArgument.Anchor.EYES, blockPos.getCenter()));
    }
    
    @Override
    protected void tick(final ServerLevel level, final Breeze owner, final long gameTime) {
        final boolean isInWater = owner.isInWater();
        if (!isInWater && owner.getBrain().checkMemory(MemoryModuleType.BREEZE_LEAVING_WATER, MemoryStatus.VALUE_PRESENT)) {
            owner.getBrain().eraseMemory(MemoryModuleType.BREEZE_LEAVING_WATER);
        }
        if (isFinishedInhaling(owner)) {
            final Vec3 vec3 = owner.getBrain().getMemory(MemoryModuleType.BREEZE_JUMP_TARGET).flatMap(blockPos -> calculateOptimalJumpVector(owner, owner.getRandom(), Vec3.atBottomCenterOf(blockPos))).orElse(null);
            if (vec3 == null) {
                owner.setPose(Pose.STANDING);
                return;
            }
            if (isInWater) {
                owner.getBrain().setMemory(MemoryModuleType.BREEZE_LEAVING_WATER, Unit.INSTANCE);
            }
            owner.playSound(SoundEvents.BREEZE_JUMP, 1.0f, 1.0f);
            owner.setPose(Pose.LONG_JUMPING);
            owner.setYRot(owner.yBodyRot);
            owner.setDiscardFriction(true);
            owner.setDeltaMovement(vec3);
        }
        else if (isFinishedJumping(owner)) {
            owner.playSound(SoundEvents.BREEZE_LAND, 1.0f, 1.0f);
            owner.setPose(Pose.STANDING);
            owner.setDiscardFriction(false);
            final boolean hasMemoryValue = owner.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY);
            owner.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_JUMP_COOLDOWN, Unit.INSTANCE, hasMemoryValue ? 2L : 10L);
            owner.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT, Unit.INSTANCE, 100L);
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final Breeze entity, final long gameTime) {
        if (entity.getPose() == Pose.LONG_JUMPING || entity.getPose() == Pose.INHALING) {
            entity.setPose(Pose.STANDING);
        }
        entity.getBrain().eraseMemory(MemoryModuleType.BREEZE_JUMP_TARGET);
        entity.getBrain().eraseMemory(MemoryModuleType.BREEZE_JUMP_INHALING);
        entity.getBrain().eraseMemory(MemoryModuleType.BREEZE_LEAVING_WATER);
    }
    
    private static boolean isFinishedInhaling(final Breeze breeze) {
        return breeze.getBrain().getMemory(MemoryModuleType.BREEZE_JUMP_INHALING).isEmpty() && breeze.getPose() == Pose.INHALING;
    }
    
    private static boolean isFinishedJumping(final Breeze breeze) {
        final boolean flag = breeze.getPose() == Pose.LONG_JUMPING;
        final boolean onGround = breeze.onGround();
        final boolean flag2 = breeze.isInWater() && breeze.getBrain().checkMemory(MemoryModuleType.BREEZE_LEAVING_WATER, MemoryStatus.VALUE_ABSENT);
        return flag && (onGround || flag2);
    }
    
    private static BlockPos snapToSurface(final LivingEntity owner, final Vec3 targetPos) {
        final ClipContext clipContext = new ClipContext(targetPos, targetPos.relative(Direction.DOWN, 10.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner);
        final HitResult hitResult = owner.level().clip(clipContext);
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            return BlockPos.containing(hitResult.getLocation()).above();
        }
        final ClipContext clipContext2 = new ClipContext(targetPos, targetPos.relative(Direction.UP, 10.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner);
        final HitResult hitResult2 = owner.level().clip(clipContext2);
        return (hitResult2.getType() == HitResult.Type.BLOCK) ? BlockPos.containing(hitResult2.getLocation()).above() : null;
    }
    
    private static boolean outOfAggroRange(final Breeze breeze, final LivingEntity target) {
        return !target.closerThan(breeze, breeze.getAttributeValue(Attributes.FOLLOW_RANGE));
    }
    
    private static boolean tooCloseForJump(final Breeze breeze, final LivingEntity target) {
        return target.distanceTo(breeze) - 4.0f <= 0.0f;
    }
    
    private static boolean canJumpFromCurrentPosition(final ServerLevel level, final Breeze breeze) {
        final BlockPos blockPos = breeze.blockPosition();
        if (level.getBlockState(blockPos).is(Blocks.HONEY_BLOCK)) {
            return false;
        }
        for (int i = 1; i <= 4; ++i) {
            final BlockPos blockPos2 = blockPos.relative(Direction.UP, i);
            if (!level.getBlockState(blockPos2).isAir() && !level.getFluidState(blockPos2).is(FluidTags.WATER)) {
                return false;
            }
        }
        return true;
    }
    
    private static Optional<Vec3> calculateOptimalJumpVector(final Breeze breeze, final RandomSource random, final Vec3 target) {
        for (final int i : Util.shuffledCopy(LongJump.ALLOWED_ANGLES, random)) {
            final float f = 0.058333334f * (float)breeze.getAttributeValue(Attributes.FOLLOW_RANGE);
            final Optional<Vec3> optional = LongJumpUtil.calculateJumpVectorForAngle(breeze, target, f, i, false);
            if (optional.isPresent()) {
                if (breeze.hasEffect(MobEffects.JUMP_BOOST)) {
                    final double d = optional.get().normalize().y * breeze.getJumpBoostPower();
                    return optional.map(vec3 -> vec3.add(0.0, d, 0.0));
                }
                return optional;
            }
        }
        return Optional.empty();
    }
    
    static {
        INHALING_DURATION_TICKS = Math.round(10.0f);
        ALLOWED_ANGLES = new ObjectArrayList<Integer>(Lists.newArrayList(40, 55, 60, 75, 80));
    }
}
