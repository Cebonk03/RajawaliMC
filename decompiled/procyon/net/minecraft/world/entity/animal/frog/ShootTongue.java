// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.frog;

import java.util.function.Supplier;
import java.util.ArrayList;
import java.util.UUID;
import java.util.List;
import net.minecraft.world.level.pathfinder.Path;
import java.util.Optional;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.behavior.Behavior;

public class ShootTongue extends Behavior<Frog>
{
    public static final int TIME_OUT_DURATION = 100;
    public static final int CATCH_ANIMATION_DURATION = 6;
    public static final int TONGUE_ANIMATION_DURATION = 10;
    private static final float EATING_DISTANCE = 1.75f;
    private static final float EATING_MOVEMENT_FACTOR = 0.75f;
    public static final int UNREACHABLE_TONGUE_TARGETS_COOLDOWN_DURATION = 100;
    public static final int MAX_UNREACHBLE_TONGUE_TARGETS_IN_MEMORY = 5;
    private int eatAnimationTimer;
    private int calculatePathCounter;
    private final SoundEvent tongueSound;
    private final SoundEvent eatSound;
    private State state;
    
    public ShootTongue(final SoundEvent tongueSound, final SoundEvent eatSound) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<WalkTarget>)MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<WalkTarget>)MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<WalkTarget>)MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT), 100);
        this.state = State.DONE;
        this.tongueSound = tongueSound;
        this.eatSound = eatSound;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Frog owner) {
        final LivingEntity livingEntity = owner.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
        final boolean canPathfindToTarget = this.canPathfindToTarget(owner, livingEntity);
        if (!canPathfindToTarget) {
            owner.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            this.addUnreachableTargetToMemory(owner, livingEntity);
        }
        return canPathfindToTarget && owner.getPose() != Pose.CROAKING && Frog.canEat(livingEntity);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Frog entity, final long gameTime) {
        return entity.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && this.state != State.DONE && !entity.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }
    
    @Override
    protected void start(final ServerLevel level, final Frog entity, final long gameTime) {
        final LivingEntity livingEntity = entity.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
        BehaviorUtils.lookAtEntity(entity, livingEntity);
        entity.setTongueTarget(livingEntity);
        entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(livingEntity.position(), 2.0f, 0));
        this.calculatePathCounter = 10;
        this.state = State.MOVE_TO_TARGET;
    }
    
    @Override
    protected void stop(final ServerLevel level, final Frog entity, final long gameTime) {
        entity.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        entity.eraseTongueTarget();
        entity.setPose(Pose.STANDING);
    }
    
    private void eatEntity(final ServerLevel level, final Frog frog) {
        level.playSound(null, frog, this.eatSound, SoundSource.NEUTRAL, 2.0f, 1.0f);
        final Optional<Entity> tongueTarget = frog.getTongueTarget();
        if (tongueTarget.isPresent()) {
            final Entity entity = tongueTarget.get();
            if (entity.isAlive()) {
                frog.doHurtTarget(level, entity);
                if (!entity.isAlive()) {
                    entity.remove(Entity.RemovalReason.KILLED, EntityRemoveEvent.Cause.DEATH);
                }
            }
        }
    }
    
    @Override
    protected void tick(final ServerLevel level, final Frog owner, final long gameTime) {
        final LivingEntity livingEntity = owner.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
        owner.setTongueTarget(livingEntity);
        switch (this.state.ordinal()) {
            case 0: {
                if (livingEntity.distanceTo(owner) < 1.75f) {
                    level.playSound(null, owner, this.tongueSound, SoundSource.NEUTRAL, 2.0f, 1.0f);
                    owner.setPose(Pose.USING_TONGUE);
                    livingEntity.setDeltaMovement(livingEntity.position().vectorTo(owner.position()).normalize().scale(0.75));
                    this.eatAnimationTimer = 0;
                    this.state = State.CATCH_ANIMATION;
                    break;
                }
                if (this.calculatePathCounter <= 0) {
                    owner.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(livingEntity.position(), 2.0f, 0));
                    this.calculatePathCounter = 10;
                    break;
                }
                --this.calculatePathCounter;
                break;
            }
            case 1: {
                if (this.eatAnimationTimer++ >= 6) {
                    this.state = State.EAT_ANIMATION;
                    this.eatEntity(level, owner);
                    break;
                }
                break;
            }
            case 2: {
                if (this.eatAnimationTimer >= 10) {
                    this.state = State.DONE;
                    break;
                }
                ++this.eatAnimationTimer;
                break;
            }
        }
    }
    
    private boolean canPathfindToTarget(final Frog frog, final LivingEntity target) {
        final Path path = frog.getNavigation().createPath(target, 0);
        return path != null && path.getDistToTarget() < 1.75f;
    }
    
    private void addUnreachableTargetToMemory(final Frog frog, final LivingEntity target) {
        final List<UUID> list = frog.getBrain().getMemory(MemoryModuleType.UNREACHABLE_TONGUE_TARGETS).orElseGet(ArrayList::new);
        final boolean flag = !list.contains(target.getUUID());
        if (list.size() == 5 && flag) {
            list.remove(0);
        }
        if (flag) {
            list.add(target.getUUID());
        }
        frog.getBrain().setMemoryWithExpiry(MemoryModuleType.UNREACHABLE_TONGUE_TARGETS, list, 100L);
    }
    
    enum State
    {
        MOVE_TO_TARGET, 
        CATCH_ANIMATION, 
        EAT_ANIMATION, 
        DONE;
    }
}
