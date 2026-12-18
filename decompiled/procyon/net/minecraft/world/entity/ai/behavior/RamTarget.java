// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.tags.BlockTags;
import java.util.Optional;
import net.minecraft.world.damagesource.DamageSource;
import java.util.List;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundSource;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import java.util.function.ToDoubleFunction;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.util.valueproviders.UniformInt;
import java.util.function.Function;
import net.minecraft.world.entity.animal.goat.Goat;

public class RamTarget extends Behavior<Goat>
{
    public static final int TIME_OUT_DURATION = 200;
    public static final float RAM_SPEED_FORCE_FACTOR = 1.65f;
    private final Function<Goat, UniformInt> getTimeBetweenRams;
    private final TargetingConditions ramTargeting;
    private final float speed;
    private final ToDoubleFunction<Goat> getKnockbackForce;
    private Vec3 ramDirection;
    private final Function<Goat, SoundEvent> getImpactSound;
    private final Function<Goat, SoundEvent> getHornBreakSound;
    
    public RamTarget(final Function<Goat, UniformInt> getTimeBetweenRams, final TargetingConditions ramTargeting, final float speed, final ToDoubleFunction<Goat> getKnockbackForce, final Function<Goat, SoundEvent> getImpactSound, final Function<Goat, SoundEvent> getHornBreakSound) {
        super(ImmutableMap.of(MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Integer>)MemoryModuleType.RAM_TARGET, MemoryStatus.VALUE_PRESENT), 200);
        this.getTimeBetweenRams = getTimeBetweenRams;
        this.ramTargeting = ramTargeting;
        this.speed = speed;
        this.getKnockbackForce = getKnockbackForce;
        this.getImpactSound = getImpactSound;
        this.getHornBreakSound = getHornBreakSound;
        this.ramDirection = Vec3.ZERO;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Goat owner) {
        return owner.getBrain().hasMemoryValue(MemoryModuleType.RAM_TARGET);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Goat entity, final long gameTime) {
        return entity.getBrain().hasMemoryValue(MemoryModuleType.RAM_TARGET);
    }
    
    @Override
    protected void start(final ServerLevel level, final Goat entity, final long gameTime) {
        final BlockPos blockPos = entity.blockPosition();
        final Brain<?> brain = entity.getBrain();
        final Vec3 vec3 = brain.getMemory(MemoryModuleType.RAM_TARGET).get();
        this.ramDirection = new Vec3(blockPos.getX() - vec3.x(), 0.0, blockPos.getZ() - vec3.z()).normalize();
        brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(vec3, this.speed, 0));
    }
    
    @Override
    protected void tick(final ServerLevel level, final Goat owner, final long gameTime) {
        final List<LivingEntity> nearbyEntities = level.getNearbyEntities(LivingEntity.class, this.ramTargeting, owner, owner.getBoundingBox());
        final Brain<?> brain = owner.getBrain();
        if (!nearbyEntities.isEmpty()) {
            final LivingEntity livingEntity = nearbyEntities.get(0);
            final DamageSource damageSource = level.damageSources().noAggroMobAttack(owner);
            final float f = (float)owner.getAttributeValue(Attributes.ATTACK_DAMAGE);
            if (livingEntity.hurtServer(level, damageSource, f)) {
                EnchantmentHelper.doPostAttackEffects(level, livingEntity, damageSource);
            }
            final int i = owner.hasEffect(MobEffects.SPEED) ? (owner.getEffect(MobEffects.SPEED).getAmplifier() + 1) : 0;
            final int i2 = owner.hasEffect(MobEffects.SLOWNESS) ? (owner.getEffect(MobEffects.SLOWNESS).getAmplifier() + 1) : 0;
            final float f2 = 0.25f * (i - i2);
            final float f3 = Mth.clamp(owner.getSpeed() * 1.65f, 0.2f, 3.0f) + f2;
            final DamageSource damageSource2 = level.damageSources().mobAttack(owner);
            final float f4 = livingEntity.applyItemBlocking(level, damageSource2, f);
            final float f5 = (f4 > 0.0f) ? 0.5f : 1.0f;
            livingEntity.knockback(f5 * f3 * this.getKnockbackForce.applyAsDouble(owner), this.ramDirection.x(), this.ramDirection.z(), owner, EntityKnockbackEvent.Cause.ENTITY_ATTACK);
            this.finishRam(level, owner);
            level.playSound(null, owner, this.getImpactSound.apply(owner), SoundSource.NEUTRAL, 1.0f, 1.0f);
        }
        else if (this.hasRammedHornBreakingBlock(level, owner)) {
            level.playSound(null, owner, this.getImpactSound.apply(owner), SoundSource.NEUTRAL, 1.0f, 1.0f);
            final boolean flag = owner.dropHorn();
            if (flag) {
                level.playSound(null, owner, this.getHornBreakSound.apply(owner), SoundSource.NEUTRAL, 1.0f, 1.0f);
            }
            this.finishRam(level, owner);
        }
        else {
            final Optional<WalkTarget> memory = brain.getMemory(MemoryModuleType.WALK_TARGET);
            final Optional<Vec3> memory2 = brain.getMemory(MemoryModuleType.RAM_TARGET);
            final boolean flag2 = memory.isEmpty() || memory2.isEmpty() || memory.get().getTarget().currentPosition().closerThan(memory2.get(), 0.25);
            if (flag2) {
                this.finishRam(level, owner);
            }
        }
    }
    
    private boolean hasRammedHornBreakingBlock(final ServerLevel level, final Goat owner) {
        final Vec3 vec3 = owner.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize();
        final BlockPos blockPos = BlockPos.containing(owner.position().add(vec3));
        return level.getBlockState(blockPos).is(BlockTags.SNAPS_GOAT_HORN) || level.getBlockState(blockPos.above()).is(BlockTags.SNAPS_GOAT_HORN);
    }
    
    protected void finishRam(final ServerLevel level, final Goat owner) {
        level.broadcastEntityEvent(owner, (byte)59);
        owner.getBrain().setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, this.getTimeBetweenRams.apply(owner).sample(level.random));
        owner.getBrain().eraseMemory(MemoryModuleType.RAM_TARGET);
    }
}
