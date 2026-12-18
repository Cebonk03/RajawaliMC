// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityTargetEvent;
import com.mojang.datafixers.kinds.OptionalBox;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.Mob;

public class StopAttackingIfTargetInvalid
{
    private static final int TIMEOUT_TO_GET_WITHIN_ATTACK_RANGE = 200;
    
    public static <E extends Mob> BehaviorControl<E> create(final TargetErasedCallback<E> onStopAttacking) {
        return create((level, entity) -> false, onStopAttacking, true);
    }
    
    public static <E extends Mob> BehaviorControl<E> create(final StopAttackCondition canStopAttacking) {
        return create(canStopAttacking, (level, entity, target) -> {}, true);
    }
    
    public static <E extends Mob> BehaviorControl<E> create() {
        return create((level, entity) -> false, (level, entity, target) -> {}, true);
    }
    
    public static <E extends Mob> BehaviorControl<E> create(final StopAttackCondition canStopAttacking, final TargetErasedCallback<E> onStopAttacking, final boolean canGrowTiredOfTryingToReachTarget) {
        return (BehaviorControl<E>)BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.ATTACK_TARGET), instance.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)).apply(instance, (memoryAccessor, memoryAccessor1) -> (level, entity, l) -> {
            final LivingEntity livingEntity = instance.get(memoryAccessor);
            if (entity.canAttack(livingEntity) && (!canGrowTiredOfTryingToReachTarget || !isTiredOfTryingToReachTarget(entity, instance.tryGet(memoryAccessor1))) && livingEntity.isAlive() && livingEntity.level() == entity.level() && !canStopAttacking.test(level, livingEntity)) {
                return 1;
            }
            else {
                EntityTargetEvent.TargetReason reason;
                if (!entity.canAttack(livingEntity)) {
                    reason = EntityTargetEvent.TargetReason.TARGET_INVALID;
                }
                else if (canGrowTiredOfTryingToReachTarget && isTiredOfTryingToReachTarget(entity, instance.tryGet(memoryAccessor1))) {
                    reason = EntityTargetEvent.TargetReason.FORGOT_TARGET;
                }
                else if (!livingEntity.isAlive()) {
                    reason = EntityTargetEvent.TargetReason.TARGET_DIED;
                }
                else if (livingEntity.level() != entity.level()) {
                    reason = EntityTargetEvent.TargetReason.TARGET_OTHER_LEVEL;
                }
                else {
                    reason = EntityTargetEvent.TargetReason.TARGET_INVALID;
                }
                final EntityTargetEvent event = CraftEventFactory.callEntityTargetLivingEvent(entity, null, reason);
                if (event.isCancelled()) {
                    return 0;
                }
                else if (event.getTarget() != null) {
                    entity.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, ((CraftLivingEntity)event.getTarget()).getHandle());
                    return 1;
                }
                else {
                    onStopAttacking.accept(level, entity, livingEntity);
                    memoryAccessor.erase();
                    return 1;
                }
            }
        }));
    }
    
    private static boolean isTiredOfTryingToReachTarget(final LivingEntity entity, final Optional<Long> timeSinceInvalidTarget) {
        return timeSinceInvalidTarget.isPresent() && entity.level().getGameTime() - timeSinceInvalidTarget.get() > 200L;
    }
    
    @FunctionalInterface
    public interface StopAttackCondition
    {
        boolean test(final ServerLevel p0, final LivingEntity p1);
    }
    
    @FunctionalInterface
    public interface TargetErasedCallback<E>
    {
        void accept(final ServerLevel p0, final E p1, final LivingEntity p2);
    }
}
