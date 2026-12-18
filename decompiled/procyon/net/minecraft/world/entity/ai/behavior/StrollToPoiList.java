// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.core.Position;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import org.apache.commons.lang3.mutable.MutableLong;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.core.GlobalPos;
import java.util.List;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class StrollToPoiList
{
    public static BehaviorControl<Villager> create(final MemoryModuleType<List<GlobalPos>> poiListMemory, final float speedModifier, final int closeEnoughDist, final int maxDistFromPoi, final MemoryModuleType<GlobalPos> mustBeCloseToMemory) {
        final MutableLong mutableLong = new MutableLong(0L);
        return (BehaviorControl<Villager>)BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.WALK_TARGET), instance.present(poiListMemory), instance.present(mustBeCloseToMemory)).apply(instance, (walkTarget, poiList, mustBeCloseTo) -> (level, villager, gameTime) -> {
            final List<GlobalPos> list = instance.get(poiList);
            final GlobalPos globalPos = instance.get(mustBeCloseTo);
            if (list.isEmpty()) {
                return 0;
            }
            else {
                final GlobalPos globalPos2 = list.get(level.getRandom().nextInt(list.size()));
                if (globalPos2 != null && level.dimension() == globalPos2.dimension() && globalPos.pos().closerToCenterThan(villager.position(), maxDistFromPoi)) {
                    if (gameTime > mutableLong.longValue()) {
                        walkTarget.set(new WalkTarget(globalPos2.pos(), speedModifier, closeEnoughDist));
                        mutableLong.setValue(gameTime + 100L);
                    }
                    return 1;
                }
                else {
                    return 0;
                }
            }
        }));
    }
}
