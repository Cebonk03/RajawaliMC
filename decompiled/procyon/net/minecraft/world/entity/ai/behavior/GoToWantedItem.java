// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import com.mojang.datafixers.kinds.K1;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import org.bukkit.craftbukkit.entity.CraftItem;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.Entity;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.item.ItemEntity;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;

public class GoToWantedItem
{
    public static BehaviorControl<LivingEntity> create(final float speedModifier, final boolean hasTarget, final int maxDistToWalk) {
        return create(entity -> true, speedModifier, hasTarget, maxDistToWalk);
    }
    
    public static <E extends LivingEntity> BehaviorControl<E> create(final Predicate<E> canWalkToItem, final float speedModifier, final boolean hasTarget, final int maxDistToWalk) {
        return (BehaviorControl<E>)BehaviorBuilder.create(instance -> {
            final BehaviorBuilder<Object, ? extends MemoryAccessor<? extends K1, WalkTarget>> behaviorBuilder = (BehaviorBuilder<Object, ? extends MemoryAccessor<? extends K1, WalkTarget>>)(hasTarget ? instance.registered(MemoryModuleType.WALK_TARGET) : instance.absent(MemoryModuleType.WALK_TARGET));
            return instance.group(instance.registered(MemoryModuleType.LOOK_TARGET), behaviorBuilder, instance.present(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM), instance.registered(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS)).apply(instance, (lookTarget, walkTarget, nearestVisibleWantedItem, itemPickupCooldownTicks) -> (level, entity, gameTime) -> {
                ItemEntity itemEntity = instance.get(nearestVisibleWantedItem);
                if (instance.tryGet(itemPickupCooldownTicks).isEmpty() && canWalkToItem.test(entity) && itemEntity.closerThan(entity, maxDistToWalk) && entity.level().getWorldBorder().isWithinBounds(itemEntity.blockPosition()) && entity.canPickUpLoot()) {
                    if (entity instanceof Allay) {
                        final EntityTargetEvent event = CraftEventFactory.callEntityTargetEvent(entity, itemEntity, EntityTargetEvent.TargetReason.CLOSEST_ENTITY);
                        if (event.isCancelled()) {
                            return 0;
                        }
                        else {
                            final org.bukkit.entity.Entity patt0$temp = event.getTarget();
                            if (patt0$temp instanceof final CraftItem targetItem) {
                                itemEntity = targetItem.getHandle();
                            }
                            else {
                                nearestVisibleWantedItem.erase();
                                return 0;
                            }
                        }
                    }
                    new WalkTarget(new EntityTracker(itemEntity, false), speedModifier, 0);
                    final WalkTarget walkTarget3;
                    final WalkTarget walkTarget2 = walkTarget3;
                    lookTarget.set(new EntityTracker(itemEntity, true));
                    walkTarget.set(walkTarget2);
                    return 1;
                }
                else {
                    return 0;
                }
            });
        });
    }
}
