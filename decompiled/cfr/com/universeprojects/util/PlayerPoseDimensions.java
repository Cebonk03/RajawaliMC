/*
 * Decompiled with CFR 0.152.
 */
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
    private static transient /* synthetic */ String fVSatFvCII = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void reload() {
        PlayerPoseDimensions.DIMENSIONS_LOOKUP[Pose.STANDING.ordinal()] = Avatar.STANDING_DIMENSIONS;
        PlayerPoseDimensions.DIMENSIONS_LOOKUP[Pose.SLEEPING.ordinal()] = LivingEntity.SLEEPING_DIMENSIONS;
        PlayerPoseDimensions.DIMENSIONS_LOOKUP[Pose.FALL_FLYING.ordinal()] = EntityDimensions.scalable(0.6f, 0.6f).withEyeHeight(0.4f);
        if (!UniverseConfig.disableSwimmingPose) {
            PlayerPoseDimensions.DIMENSIONS_LOOKUP[Pose.SWIMMING.ordinal()] = EntityDimensions.scalable(0.6f, 0.6f).withEyeHeight(0.4f);
        }
        PlayerPoseDimensions.DIMENSIONS_LOOKUP[Pose.SPIN_ATTACK.ordinal()] = EntityDimensions.scalable(0.6f, 0.6f).withEyeHeight(0.4f);
        PlayerPoseDimensions.DIMENSIONS_LOOKUP[Pose.CROUCHING.ordinal()] = EntityDimensions.scalable(0.6f, 1.5f).withEyeHeight(1.27f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, Avatar.DEFAULT_VEHICLE_ATTACHMENT));
        PlayerPoseDimensions.DIMENSIONS_LOOKUP[Pose.DYING.ordinal()] = EntityDimensions.fixed(0.2f, 0.2f).withEyeHeight(1.62f);
    }

    static {
        PlayerPoseDimensions.reload();
        for (int itr = 0; itr < DIMENSIONS_LOOKUP.length; ++itr) {
            if (DIMENSIONS_LOOKUP[itr] != null) continue;
            PlayerPoseDimensions.DIMENSIONS_LOOKUP[itr] = Avatar.STANDING_DIMENSIONS;
        }
    }
}

