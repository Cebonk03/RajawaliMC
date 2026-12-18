// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;

public class JumpOnBed extends Behavior<Mob>
{
    private static final int MAX_TIME_TO_REACH_BED = 100;
    private static final int MIN_JUMPS = 3;
    private static final int MAX_JUMPS = 6;
    private static final int COOLDOWN_BETWEEN_JUMPS = 5;
    private final float speedModifier;
    private BlockPos targetBed;
    private int remainingTimeToReachBed;
    private int remainingJumps;
    private int remainingCooldownUntilNextJump;
    
    public JumpOnBed(final float speedModifier) {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_BED, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<BlockPos>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.speedModifier = speedModifier;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Mob owner) {
        return owner.isBaby() && this.nearBed(level, owner);
    }
    
    @Override
    protected void start(final ServerLevel level, final Mob entity, final long gameTime) {
        super.start(level, entity, gameTime);
        this.getNearestBed(entity).ifPresent(targetBed -> {
            this.targetBed = targetBed;
            this.remainingTimeToReachBed = 100;
            this.remainingJumps = 3 + level.random.nextInt(4);
            this.remainingCooldownUntilNextJump = 0;
            this.startWalkingTowardsBed(entity, targetBed);
        });
    }
    
    @Override
    protected void stop(final ServerLevel level, final Mob entity, final long gameTime) {
        super.stop(level, entity, gameTime);
        this.targetBed = null;
        this.remainingTimeToReachBed = 0;
        this.remainingJumps = 0;
        this.remainingCooldownUntilNextJump = 0;
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Mob entity, final long gameTime) {
        return entity.isBaby() && this.targetBed != null && this.isBed(level, this.targetBed) && !this.tiredOfWalking(level, entity) && !this.tiredOfJumping(level, entity);
    }
    
    @Override
    protected boolean timedOut(final long gameTime) {
        return false;
    }
    
    @Override
    protected void tick(final ServerLevel level, final Mob owner, final long gameTime) {
        if (!this.onOrOverBed(level, owner)) {
            --this.remainingTimeToReachBed;
        }
        else if (this.remainingCooldownUntilNextJump > 0) {
            --this.remainingCooldownUntilNextJump;
        }
        else if (this.onBedSurface(level, owner)) {
            owner.getJumpControl().jump();
            --this.remainingJumps;
            this.remainingCooldownUntilNextJump = 5;
        }
    }
    
    private void startWalkingTowardsBed(final Mob mob, final BlockPos pos) {
        mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(pos, this.speedModifier, 0));
    }
    
    private boolean nearBed(final ServerLevel level, final Mob mob) {
        return this.onOrOverBed(level, mob) || this.getNearestBed(mob).isPresent();
    }
    
    private boolean onOrOverBed(final ServerLevel level, final Mob mob) {
        final BlockPos blockPos = mob.blockPosition();
        final BlockPos blockPos2 = blockPos.below();
        return this.isBed(level, blockPos) || this.isBed(level, blockPos2);
    }
    
    private boolean onBedSurface(final ServerLevel level, final Mob mob) {
        return this.isBed(level, mob.blockPosition());
    }
    
    private boolean isBed(final ServerLevel level, final BlockPos pos) {
        return level.getBlockState(pos).is(BlockTags.BEDS);
    }
    
    private Optional<BlockPos> getNearestBed(final Mob mob) {
        return mob.getBrain().getMemory(MemoryModuleType.NEAREST_BED);
    }
    
    private boolean tiredOfWalking(final ServerLevel level, final Mob mob) {
        return !this.onOrOverBed(level, mob) && this.remainingTimeToReachBed <= 0;
    }
    
    private boolean tiredOfJumping(final ServerLevel level, final Mob mob) {
        return this.onOrOverBed(level, mob) && this.remainingJumps <= 0;
    }
}
