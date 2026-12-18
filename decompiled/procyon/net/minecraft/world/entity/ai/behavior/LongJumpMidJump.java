// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Mob;

public class LongJumpMidJump extends Behavior<Mob>
{
    public static final int TIME_OUT_DURATION = 100;
    private final UniformInt timeBetweenLongJumps;
    private final SoundEvent landingSound;
    
    public LongJumpMidJump(final UniformInt timeBetweenLongJumps, final SoundEvent landingSound) {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<PositionTracker>)MemoryModuleType.LONG_JUMP_MID_JUMP, MemoryStatus.VALUE_PRESENT), 100);
        this.timeBetweenLongJumps = timeBetweenLongJumps;
        this.landingSound = landingSound;
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Mob entity, final long gameTime) {
        return !entity.onGround();
    }
    
    @Override
    protected void start(final ServerLevel level, final Mob entity, final long gameTime) {
        entity.setDiscardFriction(true);
        entity.setPose(Pose.LONG_JUMPING);
    }
    
    @Override
    protected void stop(final ServerLevel level, final Mob entity, final long gameTime) {
        if (entity.onGround()) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.10000000149011612, 1.0, 0.10000000149011612));
            level.playSound(null, entity, this.landingSound, SoundSource.NEUTRAL, 2.0f, 1.0f);
        }
        entity.setDiscardFriction(false);
        entity.setPose(Pose.STANDING);
        entity.getBrain().eraseMemory(MemoryModuleType.LONG_JUMP_MID_JUMP);
        entity.getBrain().setMemory(MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, this.timeBetweenLongJumps.sample(level.random));
    }
}
