// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.core.SectionPos;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public class GoToClosestVillage
{
    public static BehaviorControl<Villager> create(final float speedModifier, final int closeEnoughDist) {
        return (BehaviorControl<Villager>)BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance, walkTarget -> (level, villager, gameTime) -> {
            if (level.isVillage(villager.blockPosition())) {
                return 0;
            }
            else {
                final PoiManager poiManager = level.getPoiManager();
                final int i = poiManager.sectionsToVillage(SectionPos.of(villager.blockPosition()));
                Vec3 vec3 = null;
                for (int i2 = 0; i2 < 5; ++i2) {
                    final Vec3 pos = LandRandomPos.getPos(villager, 15, 7, pos1 -> -poiManager.sectionsToVillage(SectionPos.of(pos1)));
                    if (pos != null) {
                        final int i3 = poiManager.sectionsToVillage(SectionPos.of(BlockPos.containing(pos)));
                        if (i3 < i) {
                            vec3 = pos;
                            break;
                        }
                        else if (i3 == i) {
                            vec3 = pos;
                        }
                    }
                }
                if (vec3 != null) {
                    walkTarget.set(new WalkTarget(vec3, speedModifier, closeEnoughDist));
                }
                return 1;
            }
        }));
    }
}
