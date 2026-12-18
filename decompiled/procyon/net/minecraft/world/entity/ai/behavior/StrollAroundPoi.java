// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import java.util.Optional;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.core.Position;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import org.apache.commons.lang3.mutable.MutableLong;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class StrollAroundPoi
{
    private static final int MIN_TIME_BETWEEN_STROLLS = 180;
    private static final int STROLL_MAX_XZ_DIST = 8;
    private static final int STROLL_MAX_Y_DIST = 6;
    
    public static OneShot<PathfinderMob> create(final MemoryModuleType<GlobalPos> poiPosMemory, final float speedModifier, final int maxDistFromPoi) {
        final MutableLong mutableLong = new MutableLong(0L);
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.WALK_TARGET), instance.present(poiPosMemory)).apply(instance, (walkTarget, poiPos) -> (level, mob, gameTime) -> {
            final GlobalPos globalPos = instance.get(poiPos);
            if (level.dimension() != globalPos.dimension() || !globalPos.pos().closerToCenterThan(mob.position(), maxDistFromPoi)) {
                return 0;
            }
            else if (gameTime <= mutableLong.longValue()) {
                return 1;
            }
            else {
                final Optional<Vec3> optional = Optional.ofNullable(LandRandomPos.getPos(mob, 8, 6));
                walkTarget.setOrErase(optional.map(targetPos -> new WalkTarget(targetPos, speedModifier, 1)));
                mutableLong.setValue(gameTime + 180L);
                return 1;
            }
        }));
    }
}
