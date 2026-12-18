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
import java.util.Optional;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.PathfinderMob;

public class VillageBoundRandomStroll
{
    private static final int MAX_XZ_DIST = 10;
    private static final int MAX_Y_DIST = 7;
    
    public static OneShot<PathfinderMob> create(final float speedModifier) {
        return create(speedModifier, 10, 7);
    }
    
    public static OneShot<PathfinderMob> create(final float speedModifier, final int maxHorizontalDist, final int maxVerticalDist) {
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance, walkTarget -> (level, mob, gameTime) -> {
            final BlockPos blockPos = mob.blockPosition();
            Vec3 pos;
            if (level.isVillage(blockPos)) {
                pos = LandRandomPos.getPos(mob, maxHorizontalDist, maxVerticalDist);
            }
            else {
                final SectionPos sectionPos = SectionPos.of(blockPos);
                final SectionPos sectionPos2 = BehaviorUtils.findSectionClosestToVillage(level, sectionPos, 2);
                if (sectionPos2 != sectionPos) {
                    pos = DefaultRandomPos.getPosTowards(mob, maxHorizontalDist, maxVerticalDist, Vec3.atBottomCenterOf(sectionPos2.center()), 1.5707963705062866);
                }
                else {
                    pos = LandRandomPos.getPos(mob, maxHorizontalDist, maxVerticalDist);
                }
            }
            walkTarget.setOrErase(Optional.ofNullable(pos).map(target -> new WalkTarget(target, speedModifier, 0)));
            return 1;
        }));
    }
}
