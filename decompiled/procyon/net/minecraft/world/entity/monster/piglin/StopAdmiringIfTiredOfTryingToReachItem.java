// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.piglin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.OptionalBox;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;

public class StopAdmiringIfTiredOfTryingToReachItem
{
    public static BehaviorControl<LivingEntity> create(final int maxTimeToReachItem, final int disableDuration) {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.ADMIRING_ITEM), instance.present(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM), instance.registered(MemoryModuleType.TIME_TRYING_TO_REACH_ADMIRE_ITEM), instance.registered(MemoryModuleType.DISABLE_WALK_TO_ADMIRE_ITEM)).apply(instance, (admiringItem, nearestVisibleWantedItem, timeTryingToReachAdmireItem, disableWalkToAdmireItem) -> (level, entity, gameTime) -> {
            if (!entity.getOffhandItem().isEmpty()) {
                return 0;
            }
            else {
                final Optional<Integer> optional = instance.tryGet(timeTryingToReachAdmireItem);
                if (optional.isEmpty()) {
                    timeTryingToReachAdmireItem.set(0);
                }
                else {
                    final int i = optional.get();
                    if (i > maxTimeToReachItem) {
                        admiringItem.erase();
                        timeTryingToReachAdmireItem.erase();
                        disableWalkToAdmireItem.setWithExpiry(true, disableDuration);
                    }
                    else {
                        timeTryingToReachAdmireItem.set(i + 1);
                    }
                }
                return 1;
            }
        }));
    }
}
