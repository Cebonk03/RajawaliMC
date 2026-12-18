/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.apache.commons.lang3.mutable.MutableLong;

public class TryFindLandNearWater {
    private static transient /* synthetic */ String KMDLTafkji = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static BehaviorControl<PathfinderMob> create(int range, float speedModifier) {
        MutableLong mutableLong = new MutableLong(0L);
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.ATTACK_TARGET), instance.absent(MemoryModuleType.WALK_TARGET), instance.registered(MemoryModuleType.LOOK_TARGET)).apply(instance, (attackTarget, walkTarget, lookTarget) -> (level, mob, gameTime) -> {
            if (level.getFluidState(mob.blockPosition()).is(FluidTags.WATER)) {
                return false;
            }
            if (gameTime < mutableLong.longValue()) {
                mutableLong.setValue(gameTime + 40L);
                return true;
            }
            CollisionContext collisionContext = CollisionContext.of(mob);
            BlockPos blockPos = mob.blockPosition();
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            block0: for (BlockPos blockPos1 : BlockPos.withinManhattan(blockPos, range, range, range)) {
                if (blockPos1.getX() == blockPos.getX() && blockPos1.getZ() == blockPos.getZ() || !level.getBlockState(blockPos1).getCollisionShape(level, blockPos1, collisionContext).isEmpty() || level.getBlockState(mutableBlockPos.setWithOffset((Vec3i)blockPos1, Direction.DOWN)).getCollisionShape(level, blockPos1, collisionContext).isEmpty()) continue;
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    mutableBlockPos.setWithOffset((Vec3i)blockPos1, direction);
                    if (!level.getBlockState(mutableBlockPos).isAir() || !level.getBlockState(mutableBlockPos.move(Direction.DOWN)).is(Blocks.WATER)) continue;
                    lookTarget.set(new BlockPosTracker(blockPos1));
                    walkTarget.set(new WalkTarget(new BlockPosTracker(blockPos1), speedModifier, 0));
                    break block0;
                }
            }
            mutableLong.setValue(gameTime + 40L);
            return true;
        }));
    }
}

