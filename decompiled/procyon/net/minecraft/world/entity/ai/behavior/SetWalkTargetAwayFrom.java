// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.core.Position;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import com.mojang.datafixers.kinds.OptionalBox;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class SetWalkTargetAwayFrom
{
    public static BehaviorControl<PathfinderMob> pos(final MemoryModuleType<BlockPos> walkTargetAwayFromMemory, final float speedModifier, final int desiredDistance, final boolean hasTarget) {
        return create((MemoryModuleType<Vec3i>)walkTargetAwayFromMemory, speedModifier, desiredDistance, hasTarget, Vec3::atBottomCenterOf);
    }
    
    public static OneShot<PathfinderMob> entity(final MemoryModuleType<? extends Entity> walkTargetAwayFromMemory, final float speedModifier, final int desiredDistance, final boolean hasTarget) {
        return create(walkTargetAwayFromMemory, speedModifier, desiredDistance, hasTarget, Entity::position);
    }
    
    private static <T> OneShot<PathfinderMob> create(final MemoryModuleType<T> walkTargetAwayFromMemory, final float speedModifier, final int desiredDistance, final boolean hasTarget, final Function<T, Vec3> toPosition) {
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.WALK_TARGET), instance.present(walkTargetAwayFromMemory)).apply(instance, (walkTarget, walkTargetAwayFrom) -> (level, mob, gameTime) -> {
            final Optional<WalkTarget> optional = instance.tryGet(walkTarget);
            if (optional.isPresent() && !hasTarget) {
                return 0;
            }
            else {
                final Vec3 vec3 = mob.position();
                final Vec3 vec4 = toPosition.apply(instance.get(walkTargetAwayFrom));
                if (!vec3.closerThan(vec4, desiredDistance)) {
                    return 0;
                }
                else {
                    if (optional.isPresent() && optional.get().getSpeedModifier() == speedModifier) {
                        final Vec3 vec5 = optional.get().getTarget().currentPosition().subtract(vec3);
                        final Vec3 vec6 = vec4.subtract(vec3);
                        if (vec5.dot(vec6) < 0.0) {
                            return 0;
                        }
                    }
                    int i = 0;
                    while (i < 10) {
                        final Vec3 vec7 = LandRandomPos.getPosAway(mob, 16, 7, vec4);
                        if (vec7 != null) {
                            walkTarget.set(new WalkTarget(vec7, speedModifier, 0));
                            break;
                        }
                        else {
                            ++i;
                        }
                    }
                    return 1;
                }
            }
        }));
    }
}
