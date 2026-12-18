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
import net.minecraft.core.Position;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.apache.commons.lang3.mutable.MutableLong;
import net.minecraft.world.entity.PathfinderMob;

public class TryFindWater
{
    public static BehaviorControl<PathfinderMob> create(final int range, final float speedModifier) {
        final MutableLong mutableLong = new MutableLong(0L);
        return (BehaviorControl<PathfinderMob>)BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.ATTACK_TARGET), instance.absent(MemoryModuleType.WALK_TARGET), instance.registered(MemoryModuleType.LOOK_TARGET)).apply(instance, (attackTarget, walkTarget, lookTarget) -> (level, mob, gameTime) -> {
            if (level.getFluidState(mob.blockPosition()).is(FluidTags.WATER)) {
                return 0;
            }
            else if (gameTime < mutableLong.longValue()) {
                mutableLong.setValue(gameTime + 20L + 2L);
                return 1;
            }
            else {
                BlockPos blockPos = null;
                BlockPos blockPos2 = null;
                final BlockPos blockPos3 = mob.blockPosition();
                BlockPos.withinManhattan(blockPos3, range, range, range).iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final BlockPos blockPos4 = iterator.next();
                    if (blockPos4.getX() != blockPos3.getX() || blockPos4.getZ() != blockPos3.getZ()) {
                        final BlockState blockState = mob.level().getBlockState(blockPos4.above());
                        final BlockState blockState2 = mob.level().getBlockState(blockPos4);
                        if (blockState2.is(Blocks.WATER)) {
                            if (blockState.isAir()) {
                                blockPos = blockPos4.immutable();
                                break;
                            }
                            else if (blockPos2 == null && !blockPos4.closerToCenterThan(mob.position(), 1.5)) {
                                blockPos2 = blockPos4.immutable();
                            }
                            else {
                                continue;
                            }
                        }
                        else {
                            continue;
                        }
                    }
                }
                if (blockPos == null) {
                    blockPos = blockPos2;
                }
                if (blockPos != null) {
                    lookTarget.set(new BlockPosTracker(blockPos));
                    new WalkTarget(new BlockPosTracker(blockPos), speedModifier, 0);
                    final WalkTarget value;
                    walkTarget.set(value);
                }
                mutableLong.setValue(gameTime + 40L);
                return 1;
            }
        }));
    }
}
