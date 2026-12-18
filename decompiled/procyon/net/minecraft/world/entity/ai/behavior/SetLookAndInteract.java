// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.Entity;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;

public class SetLookAndInteract
{
    public static BehaviorControl<LivingEntity> create(final EntityType<?> entityType, final int maxDist) {
        final int i = maxDist * maxDist;
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.LOOK_TARGET), instance.absent(MemoryModuleType.INTERACTION_TARGET), instance.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)).apply(instance, (lookTarget, interactionTarget, nearestVisibleLivingEntities) -> (level, entity, gameTime) -> {
            final Optional<LivingEntity> optional = instance.get(nearestVisibleLivingEntities).findClosest(nearEntity -> entityType == nearEntity.getType() && nearEntity.distanceToSqr(entity) <= i);
            if (optional.isEmpty()) {
                return 0;
            }
            else {
                final LivingEntity livingEntity = optional.get();
                interactionTarget.set(livingEntity);
                lookTarget.set(new EntityTracker(livingEntity, true));
                return 1;
            }
        }));
    }
}
