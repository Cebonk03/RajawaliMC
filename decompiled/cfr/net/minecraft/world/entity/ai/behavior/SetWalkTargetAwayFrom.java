/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class SetWalkTargetAwayFrom {
    private static transient /* synthetic */ String JfhpnRAoYV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static BehaviorControl<PathfinderMob> pos(MemoryModuleType<BlockPos> walkTargetAwayFromMemory, float speedModifier, int desiredDistance, boolean hasTarget) {
        return SetWalkTargetAwayFrom.create(walkTargetAwayFromMemory, speedModifier, desiredDistance, hasTarget, Vec3::atBottomCenterOf);
    }

    public static OneShot<PathfinderMob> entity(MemoryModuleType<? extends Entity> walkTargetAwayFromMemory, float speedModifier, int desiredDistance, boolean hasTarget) {
        return SetWalkTargetAwayFrom.create(walkTargetAwayFromMemory, speedModifier, desiredDistance, hasTarget, Entity::position);
    }

    private static <T> OneShot<PathfinderMob> create(MemoryModuleType<T> walkTargetAwayFromMemory, float speedModifier, int desiredDistance, boolean hasTarget, Function<T, Vec3> toPosition) {
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.WALK_TARGET), instance.present(walkTargetAwayFromMemory)).apply(instance, (walkTarget, walkTargetAwayFrom) -> (level, mob, gameTime) -> {
            Vec3 vec33;
            Vec3 vec32;
            Vec3 vec31;
            Optional optional = instance.tryGet(walkTarget);
            if (optional.isPresent() && !hasTarget) {
                return false;
            }
            Vec3 vec3 = mob.position();
            if (!vec3.closerThan(vec31 = (Vec3)toPosition.apply(instance.get(walkTargetAwayFrom)), desiredDistance)) {
                return false;
            }
            if (optional.isPresent() && ((WalkTarget)optional.get()).getSpeedModifier() == speedModifier && (vec32 = ((WalkTarget)optional.get()).getTarget().currentPosition().subtract(vec3)).dot(vec33 = vec31.subtract(vec3)) < 0.0) {
                return false;
            }
            for (int i = 0; i < 10; ++i) {
                vec33 = LandRandomPos.getPosAway(mob, 16, 7, vec31);
                if (vec33 == null) continue;
                walkTarget.set(new WalkTarget(vec33, speedModifier, 0));
                break;
            }
            return true;
        }));
    }
}

