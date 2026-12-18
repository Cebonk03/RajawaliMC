/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class BecomePassiveIfMemoryPresent {
    private static transient /* synthetic */ String KqAcLiyZdD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static BehaviorControl<LivingEntity> create(MemoryModuleType<?> pacifyingMemory, int pacifyDuration) {
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.ATTACK_TARGET), instance.absent(MemoryModuleType.PACIFIED), instance.present(pacifyingMemory)).apply(instance, instance.point(() -> "[BecomePassive if " + String.valueOf(pacifyingMemory) + " present]", (attackTarget, pacified, pacifying) -> (level, entity, gameTime) -> {
            pacified.setWithExpiry(true, pacifyDuration);
            attackTarget.erase();
            return true;
        })));
    }
}

