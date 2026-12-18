// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.animal.allay.AllayAi;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.LivingEntity;

public class GoAndGiveItemsToTarget<E extends LivingEntity & InventoryCarrier> extends Behavior<E>
{
    private static final int CLOSE_ENOUGH_DISTANCE_TO_TARGET = 3;
    private static final int ITEM_PICKUP_COOLDOWN_AFTER_THROWING = 60;
    private final Function<LivingEntity, Optional<PositionTracker>> targetPositionGetter;
    private final float speedModifier;
    
    public GoAndGiveItemsToTarget(final Function<LivingEntity, Optional<PositionTracker>> targetPositionGetter, final float speedModifier, final int duration) {
        super(Map.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<PositionTracker>)MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, MemoryStatus.REGISTERED), duration);
        this.targetPositionGetter = targetPositionGetter;
        this.speedModifier = speedModifier;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final E owner) {
        return this.canThrowItemToTarget(owner);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final E entity, final long gameTime) {
        return this.canThrowItemToTarget(entity);
    }
    
    @Override
    protected void start(final ServerLevel level, final E entity, final long gameTime) {
        this.targetPositionGetter.apply(entity).ifPresent(pos -> BehaviorUtils.setWalkAndLookTargetMemories(entity, pos, this.speedModifier, 3));
    }
    
    @Override
    protected void tick(final ServerLevel level, final E owner, final long gameTime) {
        final Optional<PositionTracker> optional = this.targetPositionGetter.apply(owner);
        if (!optional.isEmpty()) {
            final PositionTracker positionTracker = optional.get();
            final double d = positionTracker.currentPosition().distanceTo(owner.getEyePosition());
            if (d < 3.0) {
                final ItemStack itemStack = owner.getInventory().removeItem(0, 1);
                if (!itemStack.isEmpty()) {
                    throwItem(owner, itemStack, getThrowPosition(positionTracker));
                    if (owner instanceof final Allay allay) {
                        AllayAi.getLikedPlayer(allay).ifPresent(player -> this.triggerDropItemOnBlock(positionTracker, itemStack, player));
                    }
                    owner.getBrain().setMemory(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, 60);
                }
            }
        }
    }
    
    private void triggerDropItemOnBlock(final PositionTracker positionTracker, final ItemStack stack, final ServerPlayer player) {
        final BlockPos blockPos = positionTracker.currentBlockPosition().below();
        CriteriaTriggers.ALLAY_DROP_ITEM_ON_BLOCK.trigger(player, blockPos, stack);
    }
    
    private boolean canThrowItemToTarget(final E target) {
        if (target.getInventory().isEmpty()) {
            return false;
        }
        final Optional<PositionTracker> optional = this.targetPositionGetter.apply(target);
        return optional.isPresent();
    }
    
    private static Vec3 getThrowPosition(final PositionTracker positionTracker) {
        return positionTracker.currentPosition().add(0.0, 1.0, 0.0);
    }
    
    public static void throwItem(final LivingEntity entity, final ItemStack stack, final Vec3 throwPos) {
        final Vec3 vec3 = new Vec3(0.20000000298023224, 0.30000001192092896, 0.20000000298023224);
        BehaviorUtils.throwItem(entity, stack, throwPos, vec3, 0.2f);
        final Level level = entity.level();
        if (level.getGameTime() % 7L == 0L && level.random.nextDouble() < 0.9) {
            final float random = Util.getRandom(Allay.THROW_SOUND_PITCHES, level.getRandom());
            level.playSound(null, entity, SoundEvents.ALLAY_THROW, SoundSource.NEUTRAL, 1.0f, random);
        }
    }
}
