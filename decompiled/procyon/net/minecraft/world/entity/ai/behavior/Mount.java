// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.Entity;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;

public class Mount
{
    private static final int CLOSE_ENOUGH_TO_START_RIDING_DIST = 1;
    
    public static BehaviorControl<LivingEntity> create(final float speedModifier) {
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.LOOK_TARGET), instance.absent(MemoryModuleType.WALK_TARGET), instance.present(MemoryModuleType.RIDE_TARGET)).apply(instance, (lookTarget, walkTarget, rideTarget) -> (level, entity, gameTime) -> {
            if (entity.isPassenger()) {
                return 0;
            }
            else {
                final Entity entity2 = instance.get(rideTarget);
                if (entity2.closerThan(entity, 1.0)) {
                    entity.startRiding(entity2);
                }
                else {
                    lookTarget.set(new EntityTracker(entity2, true));
                    new WalkTarget(new EntityTracker(entity2, false), speedModifier, 1);
                    final WalkTarget value;
                    walkTarget.set(value);
                }
                return 1;
            }
        }));
    }
}
