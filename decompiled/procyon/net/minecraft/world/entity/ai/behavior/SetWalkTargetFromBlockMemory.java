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
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import com.mojang.datafixers.kinds.OptionalBox;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class SetWalkTargetFromBlockMemory
{
    public static OneShot<Villager> create(final MemoryModuleType<GlobalPos> blockTargetMemory, final float speedModifier, final int closeEnoughDist, final int tooFarDistance, final int tooLongUnreachableDuration) {
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE), instance.absent(MemoryModuleType.WALK_TARGET), instance.present(blockTargetMemory)).apply(instance, (cantReachWalkTargetSince, walkTarget, blockTarget) -> (level, villager, gameTime) -> {
            final GlobalPos globalPos = instance.get(blockTarget);
            final Optional<Long> optional = instance.tryGet(cantReachWalkTargetSince);
            if (globalPos.dimension() == level.dimension() && (!optional.isPresent() || level.getGameTime() - optional.get() <= tooLongUnreachableDuration)) {
                if (globalPos.pos().distManhattan(villager.blockPosition()) > tooFarDistance) {
                    Vec3 vec3 = null;
                    int i = 0;
                    final int i2 = 1000;
                    while (vec3 == null || BlockPos.containing(vec3).distManhattan(villager.blockPosition()) > tooFarDistance) {
                        vec3 = DefaultRandomPos.getPosTowards(villager, 15, 7, Vec3.atBottomCenterOf(globalPos.pos()), 1.5707963705062866);
                        if (++i == 1000) {
                            villager.releasePoi(blockTargetMemory);
                            blockTarget.erase();
                            cantReachWalkTargetSince.set(gameTime);
                            return 1;
                        }
                    }
                    walkTarget.set(new WalkTarget(vec3, speedModifier, closeEnoughDist));
                }
                else if (globalPos.pos().distManhattan(villager.blockPosition()) > closeEnoughDist) {
                    walkTarget.set(new WalkTarget(globalPos.pos(), speedModifier, closeEnoughDist));
                }
            }
            else {
                villager.releasePoi(blockTargetMemory);
                blockTarget.erase();
                cantReachWalkTargetSince.set(gameTime);
            }
            return 1;
        }));
    }
}
