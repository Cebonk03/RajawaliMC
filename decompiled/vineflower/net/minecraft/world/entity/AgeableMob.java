package net.minecraft.world.entity;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public abstract class AgeableMob extends PathfinderMob {
   public static final EntityDataAccessor<Boolean> DATA_BABY_ID = SynchedEntityData.defineId(AgeableMob.class, EntityDataSerializers.BOOLEAN);
   public static final int BABY_START_AGE = -24000;
   private static final int FORCED_AGE_PARTICLE_TICKS = 40;
   protected static final int DEFAULT_AGE = 0;
   protected static final int DEFAULT_FORCED_AGE = 0;
   protected int age = 0;
   protected int forcedAge = 0;
   protected int forcedAgeTimer;
   public boolean ageLocked;

   protected AgeableMob(EntityType<? extends AgeableMob> type, Level level) {
      super(type, level);
   }

   @Override
   public @Nullable SpawnGroupData finalizeSpawn(
      ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData
   ) {
      if (spawnGroupData == null) {
         spawnGroupData = new AgeableMob.AgeableMobGroupData(true);
      }

      AgeableMob.AgeableMobGroupData ageableMobGroupData = (AgeableMob.AgeableMobGroupData)spawnGroupData;
      if (ageableMobGroupData.isShouldSpawnBaby()
         && ageableMobGroupData.getGroupSize() > 0
         && level.getRandom().nextFloat() <= ageableMobGroupData.getBabySpawnChance()) {
         this.setAge(-24000);
      }

      ageableMobGroupData.increaseGroupSizeByOne();
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
   }

   public abstract @Nullable AgeableMob getBreedOffspring(ServerLevel var1, AgeableMob var2);

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_BABY_ID, false);
   }

   public boolean canBreed() {
      return false;
   }

   public int getAge() {
      if (this.level().isClientSide()) {
         return super.entityData.get(DATA_BABY_ID) ? -1 : 1;
      } else {
         return this.age;
      }
   }

   public void ageUp(int amount, boolean forced) {
      if (!this.ageLocked) {
         int age = this.getAge();
         int previousAge = age;
         age += amount * 20;
         if (age > 0) {
            age = 0;
         }

         int i1 = age - previousAge;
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
   }

   public void ageUp(int amount) {
      this.ageUp(amount, false);
   }

   public void setAge(int age) {
      int age1 = this.getAge();
      this.age = age;
      super.isBaby = age < 0;
      if (age1 < 0 && age >= 0 || age1 >= 0 && age < 0) {
         super.entityData.set(DATA_BABY_ID, age < 0);
         this.ageBoundaryReached();
      }
   }

   @Override
   protected void addAdditionalSaveData(ValueOutput output) {
      super.addAdditionalSaveData(output);
      output.putInt("Age", this.getAge());
      output.putInt("ForcedAge", this.forcedAge);
      output.putBoolean("AgeLocked", this.ageLocked);
   }

   @Override
   protected void readAdditionalSaveData(ValueInput input) {
      super.readAdditionalSaveData(input);
      this.setAge(input.getIntOr("Age", 0));
      this.forcedAge = input.getIntOr("ForcedAge", 0);
      this.ageLocked = input.getBooleanOr("AgeLocked", false);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      if (DATA_BABY_ID.equals(key)) {
         this.refreshDimensions();
      }

      super.onSyncedDataUpdated(key);
   }

   @Override
   public void inactiveTick() {
      super.inactiveTick();
      if (!this.level().isClientSide() && !this.ageLocked) {
         int age = this.getAge();
         if (age < 0) {
            this.setAge(++age);
         } else if (age > 0) {
            this.setAge(--age);
         }
      } else {
         this.refreshDimensions();
      }
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide() && !this.ageLocked) {
         if (this.isAlive()) {
            int age = this.getAge();
            if (age < 0) {
               this.setAge(++age);
            } else if (age > 0) {
               this.setAge(--age);
            }
         }
      } else if (this.forcedAgeTimer > 0) {
         if (this.forcedAgeTimer % 4 == 0) {
            this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
         }

         this.forcedAgeTimer--;
      }
   }

   protected void ageBoundaryReached() {
      if (!this.isBaby() && this.isPassenger() && this.getVehicle() instanceof AbstractBoat abstractBoat && !abstractBoat.hasEnoughSpaceFor(this)) {
         this.stopRiding();
      }
   }

   @Override
   public boolean isBaby() {
      return super.isBaby;
   }

   @Override
   public void setBaby(boolean baby) {
      this.setAge(baby ? -24000 : 0);
   }

   public static int getSpeedUpSecondsWhenFeeding(int ticksUntilAdult) {
      return (int)(ticksUntilAdult / 20 * 0.1F);
   }

   @VisibleForTesting
   public int getForcedAge() {
      return this.forcedAge;
   }

   @VisibleForTesting
   public int getForcedAgeTimer() {
      return this.forcedAgeTimer;
   }

   public static class AgeableMobGroupData implements SpawnGroupData {
      private int groupSize;
      private final boolean shouldSpawnBaby;
      private final float babySpawnChance;

      public AgeableMobGroupData(boolean shouldSpawnBaby, float babySpawnChance) {
         this.shouldSpawnBaby = shouldSpawnBaby;
         this.babySpawnChance = babySpawnChance;
      }

      public AgeableMobGroupData(boolean shouldSpawnBaby) {
         this(shouldSpawnBaby, 0.05F);
      }

      public AgeableMobGroupData(float babySpawnChance) {
         this(true, babySpawnChance);
      }

      public int getGroupSize() {
         return this.groupSize;
      }

      public void increaseGroupSizeByOne() {
         this.groupSize++;
      }

      public boolean isShouldSpawnBaby() {
         return this.shouldSpawnBaby;
      }

      public float getBabySpawnChance() {
         return this.babySpawnChance;
      }
   }
}
