// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import java.util.Optional;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.function.Predicate;
import net.minecraft.world.phys.Vec3;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.PathfinderMob;

public class RandomStroll
{
    private static final int MAX_XZ_DIST = 10;
    private static final int MAX_Y_DIST = 7;
    private static final int[][] SWIM_XY_DISTANCE_TIERS;
    
    public static OneShot<PathfinderMob> stroll(final float speedModifier) {
        return stroll(speedModifier, true);
    }
    
    public static OneShot<PathfinderMob> stroll(final float speedModifier, final boolean mayStrollFromWater) {
        return strollFlyOrSwim(speedModifier, mob -> LandRandomPos.getPos(mob, 10, 7), mayStrollFromWater ? (mob -> true) : (mob -> !mob.isInWater()));
    }
    
    public static BehaviorControl<PathfinderMob> stroll(final float speedModifier, final int maxHorizontalDistance, final int maxVerticalDistance) {
        return strollFlyOrSwim(speedModifier, mob -> LandRandomPos.getPos(mob, maxHorizontalDistance, maxVerticalDistance), mob -> true);
    }
    
    public static BehaviorControl<PathfinderMob> fly(final float speedModifier) {
        return strollFlyOrSwim(speedModifier, mob -> getTargetFlyPos(mob, 10, 7), mob -> true);
    }
    
    public static BehaviorControl<PathfinderMob> swim(final float speedModifier) {
        return strollFlyOrSwim(speedModifier, RandomStroll::getTargetSwimPos, Entity::isInWater);
    }
    
    private static OneShot<PathfinderMob> strollFlyOrSwim(final float speedModifier, final Function<PathfinderMob, Vec3> target, final Predicate<PathfinderMob> canStroll) {
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance, walkTarget -> (level, mob, gameTime) -> {
            if (!canStroll.test(mob)) {
                return 0;
            }
            else {
                final Optional<Vec3> optional = Optional.ofNullable((Vec3)target.apply(mob));
                walkTarget.setOrErase(optional.map(targetPos -> new WalkTarget(targetPos, speedModifier, 0)));
                return 1;
            }
        }));
    }
    
    private static Vec3 getTargetSwimPos(final PathfinderMob mob) {
        Vec3 vec3 = null;
        Vec3 vec4 = null;
        for (final int[] ints : RandomStroll.SWIM_XY_DISTANCE_TIERS) {
            if (vec3 == null) {
                vec4 = BehaviorUtils.getRandomSwimmablePos(mob, ints[0], ints[1]);
            }
            else {
                vec4 = mob.position().add(mob.position().vectorTo(vec3).normalize().multiply(ints[0], ints[1], ints[0]));
            }
            final boolean flag = GoalUtils.mobRestricted(mob, ints[0]);
            if (vec4 == null || mob.level().getFluidState(BlockPos.containing(vec4)).isEmpty() || GoalUtils.isRestricted(flag, mob, vec4)) {
                return vec3;
            }
            vec3 = vec4;
        }
        return vec4;
    }
    
    private static Vec3 getTargetFlyPos(final PathfinderMob mob, final int maxDistance, final int yRange) {
        final Vec3 viewVector = mob.getViewVector(0.0f);
        return AirAndWaterRandomPos.getPos(mob, maxDistance, yRange, -2, viewVector.x, viewVector.z, 1.5707963705062866);
    }
    
    static {
        SWIM_XY_DISTANCE_TIERS = new int[][] { { 1, 1 }, { 3, 3 }, { 5, 5 }, { 6, 5 }, { 7, 7 }, { 10, 7 } };
    }
}
