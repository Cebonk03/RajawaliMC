// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.LivingEntity;

public class WakeUp
{
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.point((level, entity, gameTime) -> {
            if (entity.isSleeping() && !entity.getBrain().isActive(Activity.REST)) {
                entity.stopSleeping();
                return 1 != 0;
            }
            else {
                return 0 != 0;
            }
        }));
    }
}
