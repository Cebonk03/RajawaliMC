// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.EntityType;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.BiPredicate;

public class StartCelebratingIfTargetDead
{
    public static BehaviorControl<LivingEntity> create(final int duration, final BiPredicate<LivingEntity, LivingEntity> canDance) {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.ATTACK_TARGET), instance.registered(MemoryModuleType.ANGRY_AT), instance.absent(MemoryModuleType.CELEBRATE_LOCATION), instance.registered(MemoryModuleType.DANCING)).apply(instance, (attackTarget, angryAt, celebrateLocation, dancing) -> (level, entity, gameTime) -> {
            final LivingEntity livingEntity = instance.get(attackTarget);
            if (!livingEntity.isDeadOrDying()) {
                return 0;
            }
            else {
                if (canDance.test(entity, livingEntity)) {
                    dancing.setWithExpiry(true, duration);
                }
                celebrateLocation.setWithExpiry(livingEntity.blockPosition(), duration);
                if (livingEntity.getType() != EntityType.PLAYER || level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS)) {
                    attackTarget.erase();
                    angryAt.erase();
                }
                return 1;
            }
        }));
    }
}
