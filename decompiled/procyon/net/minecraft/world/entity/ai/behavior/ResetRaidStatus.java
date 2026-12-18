// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.LivingEntity;

public class ResetRaidStatus
{
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.point((level, entity, gameTime) -> {
            if (level.random.nextInt(20) != 0) {
                return 0 != 0;
            }
            else {
                final Brain<?> brain = entity.getBrain();
                final Raid raidAt = level.getRaidAt(entity.blockPosition());
                if (raidAt == null || raidAt.isStopped() || raidAt.isLoss()) {
                    brain.setDefaultActivity(Activity.IDLE);
                    brain.updateActivityFromSchedule(level.environmentAttributes(), level.getGameTime(), entity.position());
                }
                return 1 != 0;
            }
        }));
    }
}
