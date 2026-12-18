// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.warden;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.core.BlockPos;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import com.mojang.datafixers.kinds.OptionalBox;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;

public class SetWardenLookTarget
{
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.LOOK_TARGET), instance.registered(MemoryModuleType.DISTURBANCE_LOCATION), instance.registered(MemoryModuleType.ROAR_TARGET), instance.absent(MemoryModuleType.ATTACK_TARGET)).apply(instance, (memoryAccessor, memoryAccessor1, memoryAccessor2, memoryAccessor3) -> (level, entity, gameTime) -> {
            final Optional<BlockPos> optional = instance.tryGet(memoryAccessor2).map((Function<? super Object, ? extends BlockPos>)Entity::blockPosition).or(() -> instance.tryGet(memoryAccessor1));
            if (optional.isEmpty()) {
                return 0;
            }
            else {
                memoryAccessor.set(new BlockPosTracker(optional.get()));
                return 1;
            }
        }));
    }
}
