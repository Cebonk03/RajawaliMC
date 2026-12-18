package net.minecraft.world.entity;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.bukkit.event.entity.EntityTargetEvent;
import org.jspecify.annotations.Nullable;

public interface NeutralMob {
   String TAG_ANGER_END_TIME = "anger_end_time";
   String TAG_ANGRY_AT = "angry_at";
   long NO_ANGER_END_TIME = -1L;

   long getPersistentAngerEndTime();

   default void setTimeToRemainAngry(long time) {
      this.setPersistentAngerEndTime(this.level().getGameTime() + time);
   }

   void setPersistentAngerEndTime(long var1);

   @Nullable EntityReference<LivingEntity> getPersistentAngerTarget();

   void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> var1);

   void startPersistentAngerTimer();

   Level level();

   default void addPersistentAngerSaveData(ValueOutput output) {
      output.putLong("anger_end_time", this.getPersistentAngerEndTime());
      output.storeNullable("angry_at", EntityReference.codec(), this.getPersistentAngerTarget());
   }

   default void readPersistentAngerSaveData(Level level, ValueInput input) {
      Optional<Long> _long = input.getLong("anger_end_time");
      if (_long.isPresent()) {
         this.setPersistentAngerEndTime(_long.get());
      } else {
         Optional<Integer> _int = input.getInt("AngerTime");
         if (_int.isPresent()) {
            this.setTimeToRemainAngry(_int.get().intValue());
         } else {
            this.setPersistentAngerEndTime(-1L);
         }
      }

      if (level instanceof ServerLevel) {
         this.setPersistentAngerTarget(EntityReference.read(input, "angry_at"));
         if (this instanceof Entity entity && !entity.firstTick) {
            this.tickInitialPersistentAnger(level);
         }
      }
   }

   default void updatePersistentAnger(ServerLevel level, boolean updateAnger) {
      LivingEntity target = this.getTarget();
      EntityReference<LivingEntity> persistentAngerTarget = this.getPersistentAngerTarget();
      if (persistentAngerTarget != null && target != null && target.getHealth() <= 0.0F && persistentAngerTarget.matches(target) && target instanceof Mob) {
         this.stopBeingAngry();
      } else {
         if (target != null) {
            boolean newTarget = persistentAngerTarget == null || !persistentAngerTarget.matches(target);
            if (newTarget) {
               this.setPersistentAngerTarget(EntityReference.of(target));
            }

            if (newTarget || updateAnger) {
               this.startPersistentAngerTimer();
            }
         }

         if (persistentAngerTarget != null && !this.isAngry() && (target == null || !isValidPlayerTarget(target) || !updateAnger)) {
            this.stopBeingAngry();
         }
      }
   }

   private static boolean isValidPlayerTarget(LivingEntity target) {
      return target instanceof Player player && !player.isCreative() && !player.isSpectator();
   }

   default boolean isAngryAt(LivingEntity entity, ServerLevel level) {
      if (!this.canAttack(entity)) {
         return false;
      }

      if (isValidPlayerTarget(entity) && this.isAngryAtAllPlayers(level)) {
         return true;
      }

      EntityReference<LivingEntity> persistentAngerTarget = this.getPersistentAngerTarget();
      return persistentAngerTarget != null && persistentAngerTarget.matches(entity);
   }

   default boolean isAngryAtAllPlayers(ServerLevel level) {
      return level.getGameRules().get(GameRules.UNIVERSAL_ANGER) && this.isAngry() && this.getPersistentAngerTarget() == null;
   }

   default boolean isAngry() {
      long persistentAngerEndTime = this.getPersistentAngerEndTime();
      if (persistentAngerEndTime > 0L) {
         long l = persistentAngerEndTime - this.level().getGameTime();
         return l > 0L;
      } else {
         return false;
      }
   }

   default void playerDied(ServerLevel level, Player player) {
      if (level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS)) {
         EntityReference<LivingEntity> persistentAngerTarget = this.getPersistentAngerTarget();
         if (persistentAngerTarget != null && persistentAngerTarget.matches(player)) {
            this.stopBeingAngry();
         }
      }
   }

   default void forgetCurrentTargetAndRefreshUniversalAnger() {
      this.stopBeingAngry();
      this.startPersistentAngerTimer();
   }

   default void stopBeingAngry() {
      this.setLastHurtByMob(null);
      this.setPersistentAngerTarget(null);
      this.setTarget(null, EntityTargetEvent.TargetReason.FORGOT_TARGET);
      this.setPersistentAngerEndTime(-1L);
   }

   @Nullable LivingEntity getLastHurtByMob();

   void setLastHurtByMob(@Nullable LivingEntity var1);

   void setTarget(@Nullable LivingEntity var1);

   boolean setTarget(@Nullable LivingEntity var1, EntityTargetEvent.@Nullable TargetReason var2);

   boolean canAttack(LivingEntity var1);

   @Nullable LivingEntity getTarget();

   default void tickInitialPersistentAnger(Level level) {
      LivingEntity target = EntityReference.getLivingEntity(this.getPersistentAngerTarget(), level);
      if (target != null) {
         this.setTarget(target, null);
      }
   }
}
