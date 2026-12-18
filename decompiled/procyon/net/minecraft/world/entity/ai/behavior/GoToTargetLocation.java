// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Vec3i;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;

public class GoToTargetLocation
{
    private static BlockPos getNearbyPos(final Mob mob, final BlockPos pos) {
        final RandomSource randomSource = mob.level().random;
        return pos.offset(getRandomOffset(randomSource), 0, getRandomOffset(randomSource));
    }
    
    private static int getRandomOffset(final RandomSource random) {
        return random.nextInt(3) - 1;
    }
    
    public static <E extends Mob> OneShot<E> create(final MemoryModuleType<BlockPos> locationMemory, final int closeEnoughDist, final float speedModifier) {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(locationMemory), instance.absent(MemoryModuleType.ATTACK_TARGET), instance.absent(MemoryModuleType.WALK_TARGET), instance.registered(MemoryModuleType.LOOK_TARGET)).apply(instance, (location, attackTarget, walkTarget, lookTarget) -> (level, mob, gameTime) -> {
            final BlockPos blockPos = instance.get(location);
            final boolean flag = blockPos.closerThan(mob.blockPosition(), closeEnoughDist);
            if (!flag) {
                BehaviorUtils.setWalkAndLookTargetMemories(mob, getNearbyPos(mob, blockPos), speedModifier, closeEnoughDist);
            }
            return 1;
        }));
    }
}
