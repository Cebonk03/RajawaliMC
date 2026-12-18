// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.squid;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;

public class GlowSquid extends Squid
{
    public static final EntityDataAccessor<Integer> DATA_DARK_TICKS_REMAINING;
    private static final int DEFAULT_DARK_TICKS_REMAINING = 0;
    
    public GlowSquid(final EntityType<? extends GlowSquid> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected ParticleOptions getInkParticle() {
        return ParticleTypes.GLOW_SQUID_INK;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GlowSquid.DATA_DARK_TICKS_REMAINING, 0);
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.GLOW_SQUID.create(level, EntitySpawnReason.BREEDING);
    }
    
    @Override
    protected SoundEvent getSquirtSound() {
        return SoundEvents.GLOW_SQUID_SQUIRT;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.GLOW_SQUID_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.GLOW_SQUID_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.GLOW_SQUID_DEATH;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("DarkTicksRemaining", this.getDarkTicksRemaining());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setDarkTicks(input.getIntOr("DarkTicksRemaining", 0));
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        final int darkTicksRemaining = this.getDarkTicksRemaining();
        if (darkTicksRemaining > 0) {
            this.setDarkTicks(darkTicksRemaining - 1);
        }
        this.level().addParticle(ParticleTypes.GLOW, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, 0.0, 0.0);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final boolean flag = super.hurtServer(level, damageSource, amount);
        if (flag) {
            this.setDarkTicks(100);
        }
        return flag;
    }
    
    public void setDarkTicks(final int darkTicks) {
        super.entityData.set(GlowSquid.DATA_DARK_TICKS_REMAINING, darkTicks);
    }
    
    public int getDarkTicksRemaining() {
        return super.entityData.get(GlowSquid.DATA_DARK_TICKS_REMAINING);
    }
    
    public static boolean checkGlowSquidSpawnRules(final EntityType<? extends LivingEntity> entityType, final ServerLevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return pos.getY() <= level.getSeaLevel() - 33 && level.getRawBrightness(pos, 0) == 0 && level.getBlockState(pos).is(Blocks.WATER);
    }
    
    static {
        DATA_DARK_TICKS_REMAINING = SynchedEntityData.defineId(GlowSquid.class, EntityDataSerializers.INT);
    }
}
