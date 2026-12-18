// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.Entity;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import java.util.function.Function;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.valueproviders.UniformInt;

public class BabyFollowAdult
{
    public static OneShot<LivingEntity> create(final UniformInt followRange, final float speedModifier) {
        return create(followRange, entity -> speedModifier, (MemoryModuleType<? extends LivingEntity>)MemoryModuleType.NEAREST_VISIBLE_ADULT, false);
    }
    
    public static OneShot<LivingEntity> create(final UniformInt followRange, final Function<LivingEntity, Float> speedModifier, final MemoryModuleType<? extends LivingEntity> nearestVisibleAdult, final boolean targetEyeHeight) {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(nearestVisibleAdult), instance.registered(MemoryModuleType.LOOK_TARGET), instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance, (memoryAccessor, memoryAccessor1, memoryAccessor2) -> (level, entity, gameTime) -> {
            if (!entity.isBaby()) {
                return 0;
            }
            else {
                final LivingEntity livingEntity = instance.get(memoryAccessor);
                if (entity.closerThan(livingEntity, followRange.getMaxValue() + 1) && !entity.closerThan(livingEntity, followRange.getMinValue())) {
                    final EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(entity, livingEntity, EntityTargetEvent.TargetReason.FOLLOW_LEADER);
                    if (event.isCancelled()) {
                        return 0;
                    }
                    else if (event.getTarget() == null) {
                        memoryAccessor.erase();
                        return 1;
                    }
                    else {
                        final LivingEntity livingEntity2 = ((CraftLivingEntity)event.getTarget()).getHandle();
                        new WalkTarget(new EntityTracker(livingEntity2, targetEyeHeight, targetEyeHeight), speedModifier.apply(entity), followRange.getMinValue() - 1);
                        final WalkTarget walkTarget2;
                        final WalkTarget walkTarget = walkTarget2;
                        memoryAccessor1.set(new EntityTracker(livingEntity2, true, targetEyeHeight));
                        memoryAccessor2.set(walkTarget);
                        return 1;
                    }
                }
                else {
                    return 0;
                }
            }
        }));
    }
}
