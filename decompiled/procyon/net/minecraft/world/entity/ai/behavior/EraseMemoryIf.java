// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.function.Predicate;

public class EraseMemoryIf
{
    public static <E extends LivingEntity> BehaviorControl<E> create(final Predicate<E> shouldEraseMemory, final MemoryModuleType<?> erasingMemory) {
        return (BehaviorControl<E>)BehaviorBuilder.create(instance -> instance.group(instance.present(erasingMemory)).apply(instance, memory -> (level, entity, gameTime) -> {
            if (shouldEraseMemory.test(entity)) {
                memory.erase();
                return 1;
            }
            else {
                return 0;
            }
        }));
    }
}
