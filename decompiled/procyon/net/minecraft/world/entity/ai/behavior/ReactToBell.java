// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.schedule.Activity;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;

public class ReactToBell
{
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.HEARD_BELL_TIME)).apply(instance, heardBellTime -> (level, entity, gameTime) -> {
            final Raid raidAt = level.getRaidAt(entity.blockPosition());
            if (raidAt == null) {
                entity.getBrain().setActiveActivityIfPossible(Activity.HIDE);
            }
            return 1;
        }));
    }
}
