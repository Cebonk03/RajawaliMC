// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.warden;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import java.util.function.Predicate;
import java.util.Objects;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import java.util.function.Function;

public class SetRoarTarget
{
    public static <E extends Warden> BehaviorControl<E> create(final Function<E, Optional<? extends LivingEntity>> targetFinder) {
        return (BehaviorControl<E>)BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.ROAR_TARGET), instance.absent(MemoryModuleType.ATTACK_TARGET), instance.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)).apply(instance, (roarTarget, attackTarget, cantReachWalkTargetSince) -> (level, warden, gameTime) -> {
            final Optional<? extends LivingEntity> optional2;
            final Optional<? extends LivingEntity> optional = optional2 = targetFinder.apply(warden);
            Objects.requireNonNull(warden);
            if (optional2.filter(warden::canTargetEntity).isEmpty()) {
                return 0;
            }
            else {
                roarTarget.set(optional.get());
                cantReachWalkTargetSince.erase();
                return 1;
            }
        }));
    }
}
