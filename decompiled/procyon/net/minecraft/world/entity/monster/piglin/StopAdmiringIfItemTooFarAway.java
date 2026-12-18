// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.piglin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import com.mojang.datafixers.kinds.OptionalBox;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;

public class StopAdmiringIfItemTooFarAway<E extends Piglin>
{
    public static BehaviorControl<LivingEntity> create(final int maxDist) {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.ADMIRING_ITEM), instance.registered(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM)).apply(instance, (admiringItem, nearestVisibleWantedItem) -> (level, entity, gameTime) -> {
            if (!entity.getOffhandItem().isEmpty()) {
                return 0;
            }
            else {
                final Optional<ItemEntity> optional = instance.tryGet(nearestVisibleWantedItem);
                if (optional.isPresent() && optional.get().closerThan(entity, maxDist)) {
                    return 0;
                }
                else {
                    admiringItem.erase();
                    return 1;
                }
            }
        }));
    }
}
