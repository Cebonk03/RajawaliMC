// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.Mob;

public class StartAttacking
{
    public static <E extends Mob> BehaviorControl<E> create(final TargetFinder<E> targetFinder) {
        return create((level, mob) -> true, targetFinder);
    }
    
    public static <E extends Mob> BehaviorControl<E> create(final StartAttackingCondition<E> condition, final TargetFinder<E> targetFinder) {
        return (BehaviorControl<E>)BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.ATTACK_TARGET), instance.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)).apply(instance, (memoryAccessor, memoryAccessor1) -> (level, entity, gameTime) -> {
            if (!condition.test(level, entity)) {
                return 0;
            }
            else {
                final Optional<? extends LivingEntity> optional = targetFinder.get(level, entity);
                if (optional.isEmpty()) {
                    return 0;
                }
                else {
                    final LivingEntity livingEntity = (LivingEntity)optional.get();
                    if (!entity.canAttack(livingEntity)) {
                        return 0;
                    }
                    else {
                        final EntityTargetEvent event = CraftEventFactory.callEntityTargetLivingEvent(entity, livingEntity, (livingEntity instanceof ServerPlayer) ? EntityTargetEvent.TargetReason.CLOSEST_PLAYER : EntityTargetEvent.TargetReason.CLOSEST_ENTITY);
                        if (event.isCancelled()) {
                            return 0;
                        }
                        else if (event.getTarget() == null) {
                            memoryAccessor.erase();
                            return 1;
                        }
                        else {
                            final LivingEntity livingEntity2 = ((CraftLivingEntity)event.getTarget()).getHandle();
                            memoryAccessor.set(livingEntity2);
                            memoryAccessor1.erase();
                            return 1;
                        }
                    }
                }
            }
        }));
    }
    
    @FunctionalInterface
    public interface StartAttackingCondition<E>
    {
        boolean test(final ServerLevel p0, final E p1);
    }
    
    @FunctionalInterface
    public interface TargetFinder<E>
    {
        Optional<? extends LivingEntity> get(final ServerLevel p0, final E p1);
    }
}
