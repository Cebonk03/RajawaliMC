/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import com.universeprojects.util.RandomUtils;
import com.universeprojects.util.pos.PositionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class InsideBrownianWalk {
    private static transient /* synthetic */ String UKOBXNBdlU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static BehaviorControl<PathfinderMob> create(float speedModifier) {
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance, walkTarget -> (level, mob, gameTime) -> {
            if (level.canSeeSky(mob.blockPosition())) {
                return false;
            }
            BlockPos blockPos = mob.blockPosition();
            BlockPos[] list = PositionUtil.betweenClosedBlockPos(blockPos.offset(-1, -1, -1), blockPos.offset(1, 1, 1));
            int i = list.length;
            while (i-- != 0) {
                int p = RandomUtils.RANDOM.nextInt(i + 1);
                BlockPos t = list[i];
                list[i] = list[p];
                list[p] = t;
            }
            for (BlockPos pos : list) {
                if (level.canSeeSky(pos) || !level.loadedAndEntityCanStandOn(pos, mob) || !level.noCollision(mob)) continue;
                walkTarget.set(new WalkTarget(pos, speedModifier, 0));
                break;
            }
            return true;
        }));
    }
}

