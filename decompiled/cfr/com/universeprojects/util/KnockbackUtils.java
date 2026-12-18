/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;

public class KnockbackUtils {
    private static transient /* synthetic */ String NSVoJBjayl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void applyLegacyKnockback(LivingEntity entity, double strength, double x, double z, @Nullable Entity attacker, EntityKnockbackEvent.Cause eventCause) {
        if (entity.random.nextDouble() > entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)) {
            double magnitude = Math.sqrt(x * x + z * z);
            double friction = UniverseConfig.knockbackFriction;
            Vec3 deltaMovement = entity.getDeltaMovement();
            double newX = deltaMovement.x / friction;
            double newY = deltaMovement.y / friction;
            double newZ = deltaMovement.z / friction;
            newX -= x / magnitude * UniverseConfig.knockbackHorizontal;
            newY += UniverseConfig.knockbackVertical;
            newZ -= z / magnitude * UniverseConfig.knockbackHorizontal;
            if (newY > UniverseConfig.knockbackVerticalLimit) {
                newY = UniverseConfig.knockbackVerticalLimit;
            }
            Vec3 diff = new Vec3(newX, newY, newZ);
            EntityKnockbackEvent event = CraftEventFactory.callEntityKnockbackEvent((CraftLivingEntity)entity.getBukkitEntity(), attacker, attacker, eventCause, strength, diff);
            if (event.isCancelled()) {
                return;
            }
            entity.needsSync = true;
            entity.setDeltaMovement(diff);
        }
    }
}

