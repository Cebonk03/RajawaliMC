// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import java.util.Iterator;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.tags.FluidTags;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.apache.commons.lang3.mutable.MutableLong;
import net.minecraft.world.entity.PathfinderMob;

public class TryFindLandNearWater
{
    public static BehaviorControl<PathfinderMob> create(final int range, final float speedModifier) {
        final MutableLong mutableLong = new MutableLong(0L);
        return (BehaviorControl<PathfinderMob>)BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.ATTACK_TARGET), instance.absent(MemoryModuleType.WALK_TARGET), instance.registered(MemoryModuleType.LOOK_TARGET)).apply(instance, (attackTarget, walkTarget, lookTarget) -> (level, mob, gameTime) -> {
            if (level.getFluidState(mob.blockPosition()).is(FluidTags.WATER)) {
                return 0;
            }
            else if (gameTime < mutableLong.longValue()) {
                mutableLong.setValue(gameTime + 40L);
                return 1;
            }
            else {
                final CollisionContext collisionContext = CollisionContext.of(mob);
                final BlockPos blockPos = mob.blockPosition();
                final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                BlockPos.withinManhattan(blockPos, range, range, range).iterator();
                final Iterator iterator;
            Label_0301_1_1_1:
                while (iterator.hasNext()) {
                    final BlockPos blockPos2 = iterator.next();
                    if ((blockPos2.getX() != blockPos.getX() || blockPos2.getZ() != blockPos.getZ()) && level.getBlockState(blockPos2).getCollisionShape(level, blockPos2, collisionContext).isEmpty() && !level.getBlockState(mutableBlockPos.setWithOffset(blockPos2, Direction.DOWN)).getCollisionShape(level, blockPos2, collisionContext).isEmpty()) {
                        Direction.Plane.HORIZONTAL.iterator();
                        final Iterator iterator2;
                        while (iterator2.hasNext()) {
                            final Direction direction = iterator2.next();
                            mutableBlockPos.setWithOffset(blockPos2, direction);
                            if (level.getBlockState(mutableBlockPos).isAir() && level.getBlockState(mutableBlockPos.move(Direction.DOWN)).is(Blocks.WATER)) {
                                lookTarget.set(new BlockPosTracker(blockPos2));
                                new WalkTarget(new BlockPosTracker(blockPos2), speedModifier, 0);
                                final WalkTarget value;
                                walkTarget.set(value);
                                break Label_0301_1_1_1;
                            }
                        }
                    }
                }
                mutableLong.setValue(gameTime + 40L);
                return 1;
            }
        }));
    }
}
