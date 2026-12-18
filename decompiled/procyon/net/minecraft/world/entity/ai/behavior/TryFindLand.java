// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.apache.commons.lang3.mutable.MutableLong;
import net.minecraft.world.entity.PathfinderMob;

public class TryFindLand
{
    private static final int COOLDOWN_TICKS = 60;
    
    public static BehaviorControl<PathfinderMob> create(final int range, final float speedModifier) {
        final MutableLong mutableLong = new MutableLong(0L);
        return (BehaviorControl<PathfinderMob>)BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.ATTACK_TARGET), instance.absent(MemoryModuleType.WALK_TARGET), instance.registered(MemoryModuleType.LOOK_TARGET)).apply(instance, (attackTarget, walkTarget, lookTarget) -> (level, mob, gameTime) -> {
            if (!level.getFluidState(mob.blockPosition()).is(FluidTags.WATER)) {
                return 0;
            }
            else if (gameTime < mutableLong.longValue()) {
                mutableLong.setValue(gameTime + 60L);
                return 1;
            }
            else {
                final BlockPos blockPos = mob.blockPosition();
                final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                final CollisionContext collisionContext = CollisionContext.of(mob);
                BlockPos.withinManhattan(blockPos, range, range, range).iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final BlockPos blockPos2 = iterator.next();
                    if (blockPos2.getX() != blockPos.getX() || blockPos2.getZ() != blockPos.getZ()) {
                        final BlockState blockState = level.getBlockState(blockPos2);
                        final BlockState blockState2 = level.getBlockState(mutableBlockPos.setWithOffset(blockPos2, Direction.DOWN));
                        if (!blockState.is(Blocks.WATER) && level.getFluidState(blockPos2).isEmpty() && blockState.getCollisionShape(level, blockPos2, collisionContext).isEmpty() && blockState2.isFaceSturdy(level, mutableBlockPos, Direction.UP)) {
                            final BlockPos blockPos3 = blockPos2.immutable();
                            lookTarget.set(new BlockPosTracker(blockPos3));
                            new WalkTarget(new BlockPosTracker(blockPos3), speedModifier, 1);
                            final WalkTarget value;
                            walkTarget.set(value);
                            break;
                        }
                        else {
                            continue;
                        }
                    }
                }
                mutableLong.setValue(gameTime + 60L);
                return 1;
            }
        }));
    }
}
