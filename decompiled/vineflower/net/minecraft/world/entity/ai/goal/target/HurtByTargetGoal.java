package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import org.bukkit.event.entity.EntityTargetEvent;
import org.jspecify.annotations.Nullable;

public class HurtByTargetGoal extends TargetGoal {
   private static final TargetingConditions HURT_BY_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight().ignoreInvisibilityTesting();
   private static final int ALERT_RANGE_Y = 10;
   private boolean alertSameType;
   private int timestamp;
   private final Class<?>[] toIgnoreDamage;
   private Class<?> @Nullable [] toIgnoreAlert;

   public HurtByTargetGoal(PathfinderMob mob, Class<?>... toIgnoreDamage) {
      super(mob, true);
      this.toIgnoreDamage = toIgnoreDamage;
      this.setFlags(EnumSet.of(Goal.Flag.TARGET));
   }

   @Override
   public boolean canUse() {
      int lastHurtByMobTimestamp = super.mob.getLastHurtByMobTimestamp();
      LivingEntity lastHurtByMob = super.mob.getLastHurtByMob();
      if (lastHurtByMobTimestamp != this.timestamp && lastHurtByMob != null) {
         if (lastHurtByMob.getType() == EntityType.PLAYER && getServerLevel(super.mob).getGameRules().get(GameRules.UNIVERSAL_ANGER)) {
            return false;
         }

         for (Class<?> clazz : this.toIgnoreDamage) {
            if (clazz.isAssignableFrom(lastHurtByMob.getClass())) {
               return false;
            }
         }

         return this.canAttack(lastHurtByMob, HURT_BY_TARGETING);
      } else {
         return false;
      }
   }

   public HurtByTargetGoal setAlertOthers(Class<?>... reinforcementTypes) {
      this.alertSameType = true;
      this.toIgnoreAlert = reinforcementTypes;
      return this;
   }

   @Override
   public void start() {
      super.mob.setTarget(super.mob.getLastHurtByMob(), EntityTargetEvent.TargetReason.TARGET_ATTACKED_ENTITY);
      super.targetMob = super.mob.getTarget();
      this.timestamp = super.mob.getLastHurtByMobTimestamp();
      super.unseenMemoryTicks = 300;
      if (this.alertSameType) {
         this.alertOthers();
      }

      super.start();
   }

   protected void alertOthers() {
      double followDistance = this.getFollowDistance();
      AABB aabb = AABB.unitCubeFromLowerCorner(super.mob.position()).inflate(followDistance, 10.0, followDistance);

      label56:
      for (Mob mob : super.mob.level().getEntitiesOfClass(super.mob.getClass(), aabb, EntitySelector.NO_SPECTATORS)) {
         if (super.mob != mob
            && mob.getTarget() == null
            && (!(super.mob instanceof TamableAnimal) || ((TamableAnimal)super.mob).getOwner() == ((TamableAnimal)mob).getOwner())
            && !mob.isAlliedTo(super.mob.getLastHurtByMob())) {
            if (this.toIgnoreAlert != null) {
               boolean flag = false;
               Class[] var8 = this.toIgnoreAlert;
               int var9 = var8.length;
               int var10 = 0;

               while (true) {
                  if (var10 < var9) {
                     Class<?> clazz = var8[var10];
                     if (mob.getClass() != clazz) {
                        var10++;
                        continue;
                     }

                     flag = true;
                  }

                  if (!flag) {
                     break;
                  }
                  continue label56;
               }
            }

            this.alertOther(mob, super.mob.getLastHurtByMob());
         }
      }
   }

   protected void alertOther(Mob mob, LivingEntity target) {
      mob.setTarget(target, EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY);
   }
}
