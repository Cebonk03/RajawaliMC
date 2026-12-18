// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;

public class SetWalkTargetFromLookTarget
{
    public static OneShot<LivingEntity> create(final float speedModifier, final int closeEnoughDist) {
        return create(entity -> true, entity -> speedModifier, closeEnoughDist);
    }
    
    public static OneShot<LivingEntity> create(final Predicate<LivingEntity> canSetWalkTarget, final Function<LivingEntity, Float> speedModifier, final int closeEnoughDist) {
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET), instance.present(MemoryModuleType.LOOK_TARGET)).apply(instance, (walkTarget, lookTarget) -> (level, entity, gameTime) -> {
            if (!canSetWalkTarget.test(entity)) {
                return 0;
            }
            else {
                walkTarget.set(new WalkTarget(instance.get(lookTarget), speedModifier.apply(entity), closeEnoughDist));
                return 1;
            }
        }));
    }
}
