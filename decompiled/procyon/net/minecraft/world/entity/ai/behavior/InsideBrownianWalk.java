// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.Entity;
import com.universeprojects.util.RandomUtils;
import com.universeprojects.util.pos.PositionUtil;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.PathfinderMob;

public class InsideBrownianWalk
{
    public static BehaviorControl<PathfinderMob> create(final float speedModifier) {
        return (BehaviorControl<PathfinderMob>)BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance, walkTarget -> (level, mob, gameTime) -> {
            if (level.canSeeSky(mob.blockPosition())) {
                return 0;
            }
            else {
                final BlockPos blockPos = mob.blockPosition();
                final BlockPos[] list = PositionUtil.betweenClosedBlockPos(blockPos.offset(-1, -1, -1), blockPos.offset(1, 1, 1));
                int i = list.length;
                while (true) {
                    i--;
                    final Object o2;
                    if (o2 != 0) {
                        final int p3 = RandomUtils.RANDOM.nextInt(i + 1);
                        final BlockPos t = list[i];
                        list[i] = list[p3];
                        list[p3] = t;
                    }
                    else {
                        break;
                    }
                }
                final BlockPos[] array;
                final int length = array.length;
                int j = 0;
                while (j < length) {
                    final BlockPos pos = array[j];
                    if (!level.canSeeSky(pos) && level.loadedAndEntityCanStandOn(pos, mob) && level.noCollision(mob)) {
                        walkTarget.set(new WalkTarget(pos, speedModifier, 0));
                        break;
                    }
                    else {
                        ++j;
                    }
                }
                return 1;
            }
        }));
    }
}
