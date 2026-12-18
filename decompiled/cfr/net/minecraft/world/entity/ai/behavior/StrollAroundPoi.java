/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableLong;

public class StrollAroundPoi {
    private static final int MIN_TIME_BETWEEN_STROLLS = 180;
    private static final int STROLL_MAX_XZ_DIST = 8;
    private static final int STROLL_MAX_Y_DIST = 6;
    private static transient /* synthetic */ String ddqVrnbttm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static OneShot<PathfinderMob> create(MemoryModuleType<GlobalPos> poiPosMemory, float speedModifier, int maxDistFromPoi) {
        MutableLong mutableLong = new MutableLong(0L);
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.WALK_TARGET), instance.present(poiPosMemory)).apply(instance, (walkTarget, poiPos) -> (level, mob, gameTime) -> {
            GlobalPos globalPos = (GlobalPos)instance.get(poiPos);
            if (level.dimension() != globalPos.dimension() || !globalPos.pos().closerToCenterThan(mob.position(), maxDistFromPoi)) {
                return false;
            }
            if (gameTime <= mutableLong.longValue()) {
                return true;
            }
            Optional<Vec3> optional = Optional.ofNullable(LandRandomPos.getPos(mob, 8, 6));
            walkTarget.setOrErase(optional.map(targetPos -> new WalkTarget((Vec3)targetPos, speedModifier, 1)));
            mutableLong.setValue(gameTime + 180L);
            return true;
        }));
    }
}

