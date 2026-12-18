// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.tags.TagKey;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.Difficulty;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class MagmaCube extends Slime
{
    public MagmaCube(final EntityType<? extends MagmaCube> type, final Level level) {
        super(type, level);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.20000000298023224);
    }
    
    public static boolean checkMagmaCubeSpawnRules(final EntityType<MagmaCube> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL;
    }
    
    @Override
    public void setSize(final int size, final boolean resetHealth) {
        super.setSize(size, resetHealth);
        this.getAttribute(Attributes.ARMOR).setBaseValue(size * 3);
    }
    
    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }
    
    @Override
    protected ParticleOptions getParticleType() {
        return ParticleTypes.FLAME;
    }
    
    @Override
    public boolean isOnFire() {
        return false;
    }
    
    @Override
    protected int getJumpDelay() {
        return super.getJumpDelay() * 4;
    }
    
    @Override
    protected void decreaseSquish() {
        super.targetSquish *= 0.9f;
    }
    
    @Override
    public void jumpFromGround() {
        final Vec3 deltaMovement = this.getDeltaMovement();
        final float f = this.getSize() * 0.1f;
        this.setDeltaMovement(deltaMovement.x, this.getJumpPower() + f, deltaMovement.z);
        super.needsSync = true;
    }
    
    @Override
    protected void jumpInLiquid(final TagKey<Fluid> fluidTag) {
        if (fluidTag == FluidTags.LAVA) {
            final Vec3 deltaMovement = this.getDeltaMovement();
            this.setDeltaMovement(deltaMovement.x, 0.22f + this.getSize() * 0.05f, deltaMovement.z);
            super.needsSync = true;
        }
        else {
            super.jumpInLiquid(fluidTag);
        }
    }
    
    @Override
    protected boolean isDealsDamage() {
        return this.isEffectiveAi();
    }
    
    @Override
    protected float getAttackDamage() {
        return super.getAttackDamage() + 2.0f;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isTiny() ? SoundEvents.MAGMA_CUBE_HURT_SMALL : SoundEvents.MAGMA_CUBE_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.isTiny() ? SoundEvents.MAGMA_CUBE_DEATH_SMALL : SoundEvents.MAGMA_CUBE_DEATH;
    }
    
    @Override
    protected SoundEvent getSquishSound() {
        return this.isTiny() ? SoundEvents.MAGMA_CUBE_SQUISH_SMALL : SoundEvents.MAGMA_CUBE_SQUISH;
    }
    
    @Override
    protected SoundEvent getJumpSound() {
        return SoundEvents.MAGMA_CUBE_JUMP;
    }
}
