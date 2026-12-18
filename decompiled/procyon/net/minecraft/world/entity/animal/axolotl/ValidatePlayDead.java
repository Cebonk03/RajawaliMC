// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.axolotl;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;

public class ValidatePlayDead
{
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.PLAY_DEAD_TICKS), instance.registered(MemoryModuleType.HURT_BY_ENTITY)).apply(instance, (memoryAccessor, memoryAccessor1) -> (level, entity, gameTime) -> {
            final int i = instance.get(memoryAccessor);
            if (i <= 0) {
                memoryAccessor.erase();
                memoryAccessor1.erase();
                entity.getBrain().useDefaultActivity();
            }
            else {
                memoryAccessor.set(i - 1);
            }
            return 1;
        }));
    }
}
