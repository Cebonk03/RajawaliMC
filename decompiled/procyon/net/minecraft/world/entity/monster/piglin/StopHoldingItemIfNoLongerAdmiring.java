// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.piglin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;

public class StopHoldingItemIfNoLongerAdmiring
{
    public static BehaviorControl<Piglin> create() {
        return (BehaviorControl<Piglin>)BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.ADMIRING_ITEM)).apply(instance, admiringItem -> (level, piglin, gameTime) -> {
            if (!piglin.getOffhandItem().isEmpty() && !piglin.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS)) {
                PiglinAi.stopHoldingOffHandItem(level, piglin, true);
                return 1;
            }
            else {
                return 0;
            }
        }));
    }
}
