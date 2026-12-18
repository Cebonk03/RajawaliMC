// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;

public class TryLaySpawnOnWaterNearLand
{
    public static BehaviorControl<LivingEntity> create(final Block spawnBlock) {
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.ATTACK_TARGET), instance.present(MemoryModuleType.WALK_TARGET), instance.present(MemoryModuleType.IS_PREGNANT)).apply(instance, (attackTarget, walkTarget, isPregnant) -> (level, entity, gameTime) -> {
            if (!entity.isInWater() && entity.onGround()) {
                final BlockPos blockPos = entity.blockPosition().below();
                Direction.Plane.HORIZONTAL.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final Direction direction = iterator.next();
                    final BlockPos blockPos2 = blockPos.relative(direction);
                    if (level.getBlockState(blockPos2).getCollisionShape(level, blockPos2).getFaceShape(Direction.UP).isEmpty() && level.getFluidState(blockPos2).is(Fluids.WATER)) {
                        final BlockPos blockPos3 = blockPos2.above();
                        if (level.getBlockState(blockPos3).isAir()) {
                            final BlockState blockState = spawnBlock.defaultBlockState();
                            if (!CraftEventFactory.callEntityChangeBlockEvent(entity, blockPos3, blockState)) {
                                isPregnant.erase();
                                return 1;
                            }
                            else {
                                level.setBlock(blockPos3, blockState, 3);
                                level.gameEvent(GameEvent.BLOCK_PLACE, blockPos3, GameEvent.Context.of(entity, blockState));
                                level.playSound(null, entity, SoundEvents.FROG_LAY_SPAWN, SoundSource.BLOCKS, 1.0f, 1.0f);
                                isPregnant.erase();
                                return 1;
                            }
                        }
                        else {
                            continue;
                        }
                    }
                }
                return 1;
            }
            else {
                return 0;
            }
        }));
    }
}
