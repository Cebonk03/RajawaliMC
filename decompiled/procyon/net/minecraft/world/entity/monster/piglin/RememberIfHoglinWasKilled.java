// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.piglin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.EntityType;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;

public class RememberIfHoglinWasKilled
{
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.ATTACK_TARGET), instance.registered(MemoryModuleType.HUNTED_RECENTLY)).apply(instance, (attackTarget, huntedRecently) -> (level, entity, gameTime) -> {
            final LivingEntity livingEntity = instance.get(attackTarget);
            if (livingEntity.getType() == EntityType.HOGLIN && livingEntity.isDeadOrDying()) {
                huntedRecently.setWithExpiry(true, PiglinAi.TIME_BETWEEN_HUNTS.sample(entity.level().random));
            }
            return 1;
        }));
    }
}
