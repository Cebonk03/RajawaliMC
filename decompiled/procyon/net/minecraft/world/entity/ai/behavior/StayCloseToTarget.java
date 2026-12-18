// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.core.Position;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.function.Predicate;
import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Function;

public class StayCloseToTarget
{
    public static BehaviorControl<LivingEntity> create(final Function<LivingEntity, Optional<PositionTracker>> targetPositionGetter, final Predicate<LivingEntity> predicate, final int closeEnoughDist, final int tooClose, final float speedModifier) {
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.LOOK_TARGET), instance.registered(MemoryModuleType.WALK_TARGET)).apply(instance, (lookTarget, walkTarget) -> (level, entity, gameTime) -> {
            final Optional<PositionTracker> optional = targetPositionGetter.apply(entity);
            if (!optional.isEmpty() && predicate.test(entity)) {
                final PositionTracker positionTracker = optional.get();
                if (entity.position().closerThan(positionTracker.currentPosition(), tooClose)) {
                    return 0;
                }
                else {
                    final PositionTracker positionTracker2 = optional.get();
                    lookTarget.set(positionTracker2);
                    walkTarget.set(new WalkTarget(positionTracker2, speedModifier, closeEnoughDist));
                    return 1;
                }
            }
            else {
                return 0;
            }
        }));
    }
}
