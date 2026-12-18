package com.universeprojects.util;

import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;

public final class PlayerPoseDimensions {
   public static final EntityDimensions[] DIMENSIONS_LOOKUP = new EntityDimensions[Pose.values().length];

   public static void reload() {
      DIMENSIONS_LOOKUP[Pose.STANDING.ordinal()] = Avatar.STANDING_DIMENSIONS;
      DIMENSIONS_LOOKUP[Pose.SLEEPING.ordinal()] = LivingEntity.SLEEPING_DIMENSIONS;
      DIMENSIONS_LOOKUP[Pose.FALL_FLYING.ordinal()] = EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F);
      if (!UniverseConfig.disableSwimmingPose) {
         DIMENSIONS_LOOKUP[Pose.SWIMMING.ordinal()] = EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F);
      }

      DIMENSIONS_LOOKUP[Pose.SPIN_ATTACK.ordinal()] = EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F);
      DIMENSIONS_LOOKUP[Pose.CROUCHING.ordinal()] = EntityDimensions.scalable(0.6F, 1.5F)
         .withEyeHeight(1.27F)
         .withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, Avatar.DEFAULT_VEHICLE_ATTACHMENT));
      DIMENSIONS_LOOKUP[Pose.DYING.ordinal()] = EntityDimensions.fixed(0.2F, 0.2F).withEyeHeight(1.62F);
   }

   static {
      reload();

      for (int itr = 0; itr < DIMENSIONS_LOOKUP.length; itr++) {
         if (DIMENSIONS_LOOKUP[itr] == null) {
            DIMENSIONS_LOOKUP[itr] = Avatar.STANDING_DIMENSIONS;
         }
      }
   }
}
