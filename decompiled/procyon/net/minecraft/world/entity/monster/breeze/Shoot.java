// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.breeze;

import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Pose;
import net.minecraft.server.level.ServerLevel;
import com.google.common.annotations.VisibleForTesting;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.Behavior;

public class Shoot extends Behavior<Breeze>
{
    private static final int ATTACK_RANGE_MAX_SQRT = 256;
    private static final int UNCERTAINTY_BASE = 5;
    private static final int UNCERTAINTY_MULTIPLIER = 4;
    private static final float PROJECTILE_MOVEMENT_SCALE = 0.7f;
    private static final int SHOOT_INITIAL_DELAY_TICKS;
    private static final int SHOOT_RECOVER_DELAY_TICKS;
    private static final int SHOOT_COOLDOWN_TICKS;
    
    @VisibleForTesting
    public Shoot() {
        super(ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_SHOOT_COOLDOWN, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_SHOOT_CHARGING, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_SHOOT_RECOVERING, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_SHOOT, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_JUMP_TARGET, MemoryStatus.VALUE_ABSENT), Shoot.SHOOT_INITIAL_DELAY_TICKS + 1 + Shoot.SHOOT_RECOVER_DELAY_TICKS);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Breeze owner) {
        return owner.getPose() == Pose.STANDING && owner.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map(livingEntity -> isTargetWithinRange(owner, livingEntity)).map(_boolean -> {
            if (!_boolean) {
                owner.getBrain().eraseMemory(MemoryModuleType.BREEZE_SHOOT);
            }
            return _boolean;
        }).orElse(false);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Breeze entity, final long gameTime) {
        return entity.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && entity.getBrain().hasMemoryValue(MemoryModuleType.BREEZE_SHOOT);
    }
    
    @Override
    protected void start(final ServerLevel level, final Breeze entity, final long gameTime) {
        entity.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent(livingEntity -> entity.setPose(Pose.SHOOTING));
        entity.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_CHARGING, Unit.INSTANCE, Shoot.SHOOT_INITIAL_DELAY_TICKS);
        entity.playSound(SoundEvents.BREEZE_INHALE, 1.0f, 1.0f);
    }
    
    @Override
    protected void stop(final ServerLevel level, final Breeze entity, final long gameTime) {
        if (entity.getPose() == Pose.SHOOTING) {
            entity.setPose(Pose.STANDING);
        }
        entity.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_COOLDOWN, Unit.INSTANCE, Shoot.SHOOT_COOLDOWN_TICKS);
        entity.getBrain().eraseMemory(MemoryModuleType.BREEZE_SHOOT);
    }
    
    @Override
    protected void tick(final ServerLevel level, final Breeze owner, final long gameTime) {
        final Brain<Breeze> brain = owner.getBrain();
        final LivingEntity livingEntity = brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
        if (livingEntity != null) {
            owner.lookAt(EntityAnchorArgument.Anchor.EYES, livingEntity.position());
            if (!brain.getMemory(MemoryModuleType.BREEZE_SHOOT_CHARGING).isPresent() && !brain.getMemory(MemoryModuleType.BREEZE_SHOOT_RECOVERING).isPresent()) {
                brain.setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_RECOVERING, Unit.INSTANCE, Shoot.SHOOT_RECOVER_DELAY_TICKS);
                final double d = livingEntity.getX() - owner.getX();
                final double d2 = livingEntity.getY(livingEntity.isPassenger() ? 0.8 : 0.3) - owner.getFiringYPosition();
                final double d3 = livingEntity.getZ() - owner.getZ();
                Projectile.spawnProjectileUsingShoot(new BreezeWindCharge(owner, level), level, ItemStack.EMPTY, d, d2, d3, 0.7f, (float)(5 - level.getDifficulty().getId() * 4));
                owner.playSound(SoundEvents.BREEZE_SHOOT, 1.5f, 1.0f);
            }
        }
    }
    
    private static boolean isTargetWithinRange(final Breeze breeze, final LivingEntity target) {
        final double d = breeze.position().distanceToSqr(target.position());
        return d < 256.0;
    }
    
    static {
        SHOOT_INITIAL_DELAY_TICKS = Math.round(15.0f);
        SHOOT_RECOVER_DELAY_TICKS = Math.round(4.0f);
        SHOOT_COOLDOWN_TICKS = Math.round(10.0f);
    }
}
