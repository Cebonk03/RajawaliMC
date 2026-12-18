// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import net.minecraft.world.phys.Vec3;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.ai.attributes.Attributes;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class KnockbackUtils
{
    public static void applyLegacyKnockback(final LivingEntity entity, final double strength, final double x, final double z, @Nullable final Entity attacker, final EntityKnockbackEvent.Cause eventCause) {
        if (entity.random.nextDouble() > entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)) {
            final double magnitude = Math.sqrt(x * x + z * z);
            final double friction = UniverseConfig.knockbackFriction;
            final Vec3 deltaMovement = entity.getDeltaMovement();
            double newX = deltaMovement.x / friction;
            double newY = deltaMovement.y / friction;
            double newZ = deltaMovement.z / friction;
            newX -= x / magnitude * UniverseConfig.knockbackHorizontal;
            newY += UniverseConfig.knockbackVertical;
            newZ -= z / magnitude * UniverseConfig.knockbackHorizontal;
            if (newY > UniverseConfig.knockbackVerticalLimit) {
                newY = UniverseConfig.knockbackVerticalLimit;
            }
            final Vec3 diff = new Vec3(newX, newY, newZ);
            final EntityKnockbackEvent event = CraftEventFactory.callEntityKnockbackEvent((CraftLivingEntity)entity.getBukkitEntity(), attacker, attacker, eventCause, strength, diff);
            if (event.isCancelled()) {
                return;
            }
            entity.needsSync = true;
            entity.setDeltaMovement(diff);
        }
    }
}
