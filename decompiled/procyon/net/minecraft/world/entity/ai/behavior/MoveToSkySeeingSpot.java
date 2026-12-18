// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import java.util.Optional;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;

public class MoveToSkySeeingSpot
{
    public static OneShot<LivingEntity> create(final float speedModifier) {
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance, walkTarget -> (level, entity, gameTime) -> {
            if (level.canSeeSky(entity.blockPosition())) {
                return 0;
            }
            else {
                final Optional<Vec3> optional = Optional.ofNullable(getOutdoorPosition(level, entity));
                optional.ifPresent(outdoorPos -> walkTarget.set(new WalkTarget(outdoorPos, speedModifier, 0)));
                return 1;
            }
        }));
    }
    
    private static Vec3 getOutdoorPosition(final ServerLevel level, final LivingEntity entity) {
        final RandomSource random = entity.getRandom();
        final BlockPos blockPos = entity.blockPosition();
        for (int i = 0; i < 10; ++i) {
            final BlockPos blockPos2 = blockPos.offset(random.nextInt(20) - 10, random.nextInt(6) - 3, random.nextInt(20) - 10);
            if (hasNoBlocksAbove(level, entity, blockPos2)) {
                return Vec3.atBottomCenterOf(blockPos2);
            }
        }
        return null;
    }
    
    public static boolean hasNoBlocksAbove(final ServerLevel level, final LivingEntity entity, final BlockPos pos) {
        return level.canSeeSky(pos) && level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() <= entity.getY();
    }
}
