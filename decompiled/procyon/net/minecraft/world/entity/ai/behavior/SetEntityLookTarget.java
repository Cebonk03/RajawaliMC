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
import java.util.function.Predicate;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;

public class SetEntityLookTarget
{
    public static BehaviorControl<LivingEntity> create(final MobCategory category, final float maxDist) {
        return create(entity -> category.equals(entity.getType().getCategory()), maxDist);
    }
    
    public static OneShot<LivingEntity> create(final EntityType<?> entityType, final float maxDist) {
        return create(entity -> entityType.equals(entity.getType()), maxDist);
    }
    
    public static OneShot<LivingEntity> create(final float maxDist) {
        return create(entity -> true, maxDist);
    }
    
    public static OneShot<LivingEntity> create(final Predicate<LivingEntity> canLootAtTarget, final float maxDist) {
        final float f = maxDist * maxDist;
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.LOOK_TARGET), instance.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)).apply(instance, (lookTarget, nearestVisibleLivingEntities) -> (level, entity, gameTime) -> {
            final Optional<LivingEntity> optional = instance.get(nearestVisibleLivingEntities).findClosest(canLootAtTarget.and(target -> target.distanceToSqr(entity) <= f && !entity.hasPassenger(target)));
            if (optional.isEmpty()) {
                return 0;
            }
            else {
                lookTarget.set(new EntityTracker(optional.get(), true));
                return 1;
            }
        }));
    }
}
