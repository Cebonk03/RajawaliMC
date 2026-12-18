// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.Entity;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import com.mojang.datafixers.kinds.App;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.EntityType;

public class InteractWith
{
    public static <T extends LivingEntity> BehaviorControl<LivingEntity> of(final EntityType<? extends T> type, final int interactionRange, final MemoryModuleType<T> interactMemory, final float speedModifier, final int maxDist) {
        return of(type, interactionRange, entity -> true, entity -> true, interactMemory, speedModifier, maxDist);
    }
    
    public static <E extends LivingEntity, T extends LivingEntity> BehaviorControl<E> of(final EntityType<? extends T> type, final int interactionRange, final Predicate<E> selfFilter, final Predicate<T> targetFilter, final MemoryModuleType<T> memory, final float speedModifier, final int maxDist) {
        final int i = interactionRange * interactionRange;
        final Predicate<LivingEntity> predicate = entity -> type.equals(entity.getType()) && targetFilter.test(entity);
        return (BehaviorControl<E>)BehaviorBuilder.create(instance -> instance.group(instance.registered(memory), instance.registered(MemoryModuleType.LOOK_TARGET), instance.absent(MemoryModuleType.WALK_TARGET), instance.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)).apply(instance, (interact, lookTarget, walkTarget, nearestVisibleLivingEntities) -> (level, entity, gameTime) -> {
            final NearestVisibleLivingEntities nearestVisibleLivingEntities2 = instance.get(nearestVisibleLivingEntities);
            if (selfFilter.test(entity) && nearestVisibleLivingEntities2.contains(predicate)) {
                final Optional<LivingEntity> optional = nearestVisibleLivingEntities2.findClosest(testEntity -> testEntity.distanceToSqr(entity) <= i && predicate.test(testEntity));
                optional.ifPresent(target -> {
                    interact.set(target);
                    lookTarget.set(new EntityTracker(target, true));
                    new WalkTarget(new EntityTracker(target, false), speedModifier, maxDist);
                    final WalkTarget value;
                    walkTarget.set(value);
                    return;
                });
                return 1;
            }
            else {
                return 0;
            }
        }));
    }
}
