/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.axolotl;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class ValidatePlayDead {
    private static transient /* synthetic */ String sOXgVrvEXi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.PLAY_DEAD_TICKS), instance.registered(MemoryModuleType.HURT_BY_ENTITY)).apply(instance, (memoryAccessor, memoryAccessor1) -> (level, entity, gameTime) -> {
            int i = (Integer)instance.get(memoryAccessor);
            if (i <= 0) {
                memoryAccessor.erase();
                memoryAccessor1.erase();
                entity.getBrain().useDefaultActivity();
            } else {
                memoryAccessor.set(i - 1);
            }
            return true;
        }));
    }
}

