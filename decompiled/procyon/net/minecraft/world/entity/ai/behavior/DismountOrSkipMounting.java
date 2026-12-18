// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.OptionalBox;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import java.util.function.BiPredicate;

public class DismountOrSkipMounting
{
    public static <E extends LivingEntity> BehaviorControl<E> create(final int maxDistanceFromVehicle, final BiPredicate<E, Entity> shouldStopRiding) {
        return (BehaviorControl<E>)BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.RIDE_TARGET)).apply(instance, rideTarget -> (level, entity, gameTime) -> {
            final Entity vehicle = entity.getVehicle();
            final Entity entity2 = instance.tryGet(rideTarget).orElse(null);
            if (vehicle == null && entity2 == null) {
                return 0;
            }
            else {
                final Entity entity3 = (vehicle == null) ? entity2 : vehicle;
                if (isVehicleValid(entity, entity3, maxDistanceFromVehicle) && !shouldStopRiding.test(entity, entity3)) {
                    return 0;
                }
                else {
                    entity.stopRiding();
                    rideTarget.erase();
                    return 1;
                }
            }
        }));
    }
    
    private static boolean isVehicleValid(final LivingEntity entity, final Entity vehicle, final int distance) {
        return vehicle.isAlive() && vehicle.closerThan(entity, distance) && vehicle.level() == entity.level();
    }
}
