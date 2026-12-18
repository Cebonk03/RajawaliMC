// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.core.GlobalPos;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;

public class RingBell
{
    private static final float BELL_RING_CHANCE = 0.95f;
    public static final int RING_BELL_FROM_DISTANCE = 3;
    
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.MEETING_POINT)).apply(instance, meetingPoint -> (level, entity, gameTime) -> {
            if (level.random.nextFloat() <= 0.95f) {
                return 0;
            }
            else {
                final BlockPos blockPos = instance.get(meetingPoint).pos();
                if (blockPos.closerThan(entity.blockPosition(), 3.0)) {
                    final BlockState blockState = level.getBlockState(blockPos);
                    if (blockState.is(Blocks.BELL)) {
                        final BellBlock bellBlock = (BellBlock)blockState.getBlock();
                        bellBlock.attemptToRing(entity, level, blockPos, null);
                    }
                }
                return 1;
            }
        }));
    }
}
