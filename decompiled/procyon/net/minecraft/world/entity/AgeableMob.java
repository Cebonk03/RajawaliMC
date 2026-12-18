// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.EntityDataAccessor;

public abstract class AgeableMob extends PathfinderMob
{
    public static final EntityDataAccessor<Boolean> DATA_BABY_ID;
    public static final int BABY_START_AGE = -24000;
    private static final int FORCED_AGE_PARTICLE_TICKS = 40;
    protected static final int DEFAULT_AGE = 0;
    protected static final int DEFAULT_FORCED_AGE = 0;
    protected int age;
    protected int forcedAge;
    protected int forcedAgeTimer;
    public boolean ageLocked;
    
    protected AgeableMob(final EntityType<? extends AgeableMob> type, final Level level) {
        super(type, level);
        this.age = 0;
        this.forcedAge = 0;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        if (spawnGroupData == null) {
            spawnGroupData = new AgeableMobGroupData(true);
        }
        final AgeableMobGroupData ageableMobGroupData = (AgeableMobGroupData)spawnGroupData;
        if (ageableMobGroupData.isShouldSpawnBaby() && ageableMobGroupData.getGroupSize() > 0 && level.getRandom().nextFloat() <= ageableMobGroupData.getBabySpawnChance()) {
            this.setAge(-24000);
        }
        ageableMobGroupData.increaseGroupSizeByOne();
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public abstract AgeableMob getBreedOffspring(final ServerLevel p0, final AgeableMob p1);
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AgeableMob.DATA_BABY_ID, false);
    }
    
    public boolean canBreed() {
        return false;
    }
    
    public int getAge() {
        if (this.level().isClientSide()) {
            return super.entityData.get(AgeableMob.DATA_BABY_ID) ? -1 : 1;
        }
        return this.age;
    }
    
    public void ageUp(final int amount, final boolean forced) {
        if (this.ageLocked) {
            return;
        }
        final int previousAge;
        int age = previousAge = this.getAge();
        age += amount * 20;
        if (age > 0) {
            age = 0;
        }
        final int i1 = age - previousAge;
        this.setAge(age);
        if (forced) {
            this.forcedAge += i1;
            if (this.forcedAgeTimer == 0) {
                this.forcedAgeTimer = 40;
            }
        }
        if (this.getAge() == 0) {
            this.setAge(this.forcedAge);
        }
    }
    
    public void ageUp(final int amount) {
        this.ageUp(amount, false);
    }
    
    public void setAge(final int age) {
        final int age2 = this.getAge();
        this.age = age;
        super.isBaby = (age < 0);
        if ((age2 < 0 && age >= 0) || (age2 >= 0 && age < 0)) {
            super.entityData.set(AgeableMob.DATA_BABY_ID, age < 0);
            this.ageBoundaryReached();
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Age", this.getAge());
        output.putInt("ForcedAge", this.forcedAge);
        output.putBoolean("AgeLocked", this.ageLocked);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setAge(input.getIntOr("Age", 0));
        this.forcedAge = input.getIntOr("ForcedAge", 0);
        this.ageLocked = input.getBooleanOr("AgeLocked", false);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (AgeableMob.DATA_BABY_ID.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    public void inactiveTick() {
        super.inactiveTick();
        if (this.level().isClientSide() || this.ageLocked) {
            this.refreshDimensions();
        }
        else {
            int age = this.getAge();
            if (age < 0) {
                this.setAge(++age);
            }
            else if (age > 0) {
                this.setAge(--age);
            }
        }
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() || this.ageLocked) {
            if (this.forcedAgeTimer > 0) {
                if (this.forcedAgeTimer % 4 == 0) {
                    this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
                }
                --this.forcedAgeTimer;
            }
        }
        else if (this.isAlive()) {
            int age = this.getAge();
            if (age < 0) {
                this.setAge(++age);
            }
            else if (age > 0) {
                this.setAge(--age);
            }
        }
    }
    
    protected void ageBoundaryReached() {
        if (!this.isBaby() && this.isPassenger()) {
            final Entity vehicle = this.getVehicle();
            if (vehicle instanceof final AbstractBoat abstractBoat) {
                if (!abstractBoat.hasEnoughSpaceFor(this)) {
                    this.stopRiding();
                }
            }
        }
    }
    
    @Override
    public boolean isBaby() {
        return super.isBaby;
    }
    
    @Override
    public void setBaby(final boolean baby) {
        this.setAge(baby ? -24000 : 0);
    }
    
    public static int getSpeedUpSecondsWhenFeeding(final int ticksUntilAdult) {
        return (int)(ticksUntilAdult / 20 * 0.1f);
    }
    
    @VisibleForTesting
    public int getForcedAge() {
        return this.forcedAge;
    }
    
    @VisibleForTesting
    public int getForcedAgeTimer() {
        return this.forcedAgeTimer;
    }
    
    static {
        DATA_BABY_ID = SynchedEntityData.defineId(AgeableMob.class, EntityDataSerializers.BOOLEAN);
    }
    
    public static class AgeableMobGroupData implements SpawnGroupData
    {
        private int groupSize;
        private final boolean shouldSpawnBaby;
        private final float babySpawnChance;
        
        public AgeableMobGroupData(final boolean shouldSpawnBaby, final float babySpawnChance) {
            this.shouldSpawnBaby = shouldSpawnBaby;
            this.babySpawnChance = babySpawnChance;
        }
        
        public AgeableMobGroupData(final boolean shouldSpawnBaby) {
            this(shouldSpawnBaby, 0.05f);
        }
        
        public AgeableMobGroupData(final float babySpawnChance) {
            this(true, babySpawnChance);
        }
        
        public int getGroupSize() {
            return this.groupSize;
        }
        
        public void increaseGroupSizeByOne() {
            ++this.groupSize;
        }
        
        public boolean isShouldSpawnBaby() {
            return this.shouldSpawnBaby;
        }
        
        public float getBabySpawnChance() {
            return this.babySpawnChance;
        }
    }
}
