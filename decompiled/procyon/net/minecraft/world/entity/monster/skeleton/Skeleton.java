// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.skeleton;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ConversionParams;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Skeleton extends AbstractSkeleton
{
    private static final int TOTAL_CONVERSION_TIME = 300;
    public static final EntityDataAccessor<Boolean> DATA_STRAY_CONVERSION_ID;
    public static final String CONVERSION_TAG = "StrayConversionTime";
    private static final int NOT_CONVERTING = -1;
    public int inPowderSnowTime;
    public int conversionTime;
    
    public Skeleton(final EntityType<? extends Skeleton> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Skeleton.DATA_STRAY_CONVERSION_ID, false);
    }
    
    public boolean isFreezeConverting() {
        return this.getEntityData().get(Skeleton.DATA_STRAY_CONVERSION_ID);
    }
    
    public void setFreezeConverting(final boolean isFrozen) {
        super.entityData.set(Skeleton.DATA_STRAY_CONVERSION_ID, isFrozen);
    }
    
    @Override
    public boolean isShaking() {
        return this.isFreezeConverting();
    }
    
    @Override
    public void tick() {
        if (!this.level().isClientSide() && this.isAlive() && !this.isNoAi()) {
            if (super.isInPowderSnow) {
                if (this.isFreezeConverting()) {
                    --this.conversionTime;
                    if (this.conversionTime < 0) {
                        this.doFreezeConversion();
                    }
                }
                else {
                    ++this.inPowderSnowTime;
                    if (this.inPowderSnowTime >= 140) {
                        this.startFreezeConversion(300);
                    }
                }
            }
            else {
                this.inPowderSnowTime = -1;
                this.setFreezeConverting(false);
            }
        }
        super.tick();
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("StrayConversionTime", this.isFreezeConverting() ? this.conversionTime : -1);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        final int intOr = input.getIntOr("StrayConversionTime", -1);
        if (intOr != -1) {
            this.startFreezeConversion(intOr);
        }
        else {
            this.setFreezeConverting(false);
        }
    }
    
    @VisibleForTesting
    public void startFreezeConversion(final int conversionTime) {
        this.conversionTime = conversionTime;
        this.setFreezeConverting(true);
    }
    
    protected void doFreezeConversion() {
        final Stray stray = this.convertTo(EntityType.STRAY, ConversionParams.single(this, true, true), mob -> {
            if (!this.isSilent()) {
                this.level().levelEvent(null, 1048, this.blockPosition(), 0);
            }
            return;
        }, EntityTransformEvent.TransformReason.FROZEN, CreatureSpawnEvent.SpawnReason.FROZEN);
        if (stray == null) {
            this.conversionTime = 300;
        }
    }
    
    @Override
    public boolean canFreeze() {
        return false;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.SKELETON_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }
    
    @Override
    SoundEvent getStepSound() {
        return SoundEvents.SKELETON_STEP;
    }
    
    static {
        DATA_STRAY_CONVERSION_ID = SynchedEntityData.defineId(Skeleton.class, EntityDataSerializers.BOOLEAN);
    }
}
