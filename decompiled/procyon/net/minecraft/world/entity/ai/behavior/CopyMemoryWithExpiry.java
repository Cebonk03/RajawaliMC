// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.function.Predicate;

public class CopyMemoryWithExpiry
{
    public static <E extends LivingEntity, T> BehaviorControl<E> create(final Predicate<E> canCopyMemory, final MemoryModuleType<? extends T> sourceMemory, final MemoryModuleType<T> targetMemory, final UniformInt durationOfCopy) {
        return (BehaviorControl<E>)BehaviorBuilder.create(instance -> instance.group(instance.present(sourceMemory), instance.absent(targetMemory)).apply(instance, (source, target) -> (level, entity, gameTime) -> {
            if (!canCopyMemory.test(entity)) {
                return 0;
            }
            else {
                target.setWithExpiry(instance.get(source), durationOfCopy.sample(level.random));
                return 1;
            }
        }));
    }
}
