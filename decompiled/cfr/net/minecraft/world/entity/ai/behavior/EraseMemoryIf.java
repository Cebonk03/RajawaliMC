/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class EraseMemoryIf {
    private static transient /* synthetic */ String sSTTQIliqP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <E extends LivingEntity> BehaviorControl<E> create(Predicate<E> shouldEraseMemory, MemoryModuleType<?> erasingMemory) {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(erasingMemory)).apply(instance, memory -> (level, entity, gameTime) -> {
            if (shouldEraseMemory.test(entity)) {
                memory.erase();
                return true;
            }
            return false;
        }));
    }
}

