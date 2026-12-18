// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;

public class ItemBasedSteering
{
    private static final int MIN_BOOST_TIME = 140;
    private static final int MAX_BOOST_TIME = 700;
    private final SynchedEntityData entityData;
    private final EntityDataAccessor<Integer> boostTimeAccessor;
    public boolean boosting;
    public int boostTime;
    
    public ItemBasedSteering(final SynchedEntityData entityData, final EntityDataAccessor<Integer> boostTimeAccessor) {
        this.entityData = entityData;
        this.boostTimeAccessor = boostTimeAccessor;
    }
    
    public void onSynced() {
        this.boosting = true;
        this.boostTime = 0;
    }
    
    public boolean boost(final RandomSource random) {
        if (this.boosting) {
            return false;
        }
        this.boosting = true;
        this.boostTime = 0;
        this.entityData.set(this.boostTimeAccessor, random.nextInt(841) + 140);
        return true;
    }
    
    public void tickBoost() {
        if (this.boosting && this.boostTime++ > this.boostTimeTotal()) {
            this.boosting = false;
        }
    }
    
    public float boostFactor() {
        return this.boosting ? (1.0f + 1.15f * Mth.sin(this.boostTime / (float)this.boostTimeTotal() * 3.1415927f)) : 1.0f;
    }
    
    public int boostTimeTotal() {
        return this.entityData.get(this.boostTimeAccessor);
    }
    
    public void setBoostTicks(final int ticks) {
        this.boosting = true;
        this.boostTime = 0;
        this.entityData.set(this.boostTimeAccessor, ticks);
    }
}
