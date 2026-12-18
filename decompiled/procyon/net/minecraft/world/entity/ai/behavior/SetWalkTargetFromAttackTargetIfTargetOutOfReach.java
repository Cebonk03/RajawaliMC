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
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import com.mojang.datafixers.kinds.OptionalBox;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Function;
import net.minecraft.world.entity.Mob;

public class SetWalkTargetFromAttackTargetIfTargetOutOfReach
{
    private static final int PROJECTILE_ATTACK_RANGE_BUFFER = 1;
    
    public static BehaviorControl<Mob> create(final float speedModifier) {
        return create(entity -> speedModifier);
    }
    
    public static BehaviorControl<Mob> create(final Function<LivingEntity, Float> speedModifier) {
        return (BehaviorControl<Mob>)BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.WALK_TARGET), instance.registered(MemoryModuleType.LOOK_TARGET), instance.present(MemoryModuleType.ATTACK_TARGET), instance.registered(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)).apply(instance, (walkTarget, lookTarget, attackTarget, nearestVisibleLivingEntities) -> (level, mob, gameTime) -> {
            final LivingEntity livingEntity = instance.get(attackTarget);
            final Optional<NearestVisibleLivingEntities> optional = instance.tryGet(nearestVisibleLivingEntities);
            if (optional.isPresent() && optional.get().contains(livingEntity) && BehaviorUtils.isWithinAttackRange(mob, livingEntity, 1)) {
                walkTarget.erase();
            }
            else {
                lookTarget.set(new EntityTracker(livingEntity, true));
                new WalkTarget(new EntityTracker(livingEntity, false), speedModifier.apply(mob), 0);
                final WalkTarget value;
                walkTarget.set(value);
            }
            return 1;
        }));
    }
}
