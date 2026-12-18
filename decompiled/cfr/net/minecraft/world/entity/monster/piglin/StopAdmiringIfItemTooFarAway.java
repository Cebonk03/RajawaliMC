/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.monster.piglin;

import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;

public class StopAdmiringIfItemTooFarAway<E extends Piglin> {
    private static transient /* synthetic */ String hShUuRpwyh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static BehaviorControl<LivingEntity> create(int maxDist) {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.ADMIRING_ITEM), instance.registered(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM)).apply(instance, (admiringItem, nearestVisibleWantedItem) -> (level, entity, gameTime) -> {
            if (!entity.getOffhandItem().isEmpty()) {
                return false;
            }
            Optional optional = instance.tryGet(nearestVisibleWantedItem);
            if (optional.isPresent() && ((ItemEntity)optional.get()).closerThan(entity, maxDist)) {
                return false;
            }
            admiringItem.erase();
            return true;
        }));
    }
}

