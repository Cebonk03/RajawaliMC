// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.warden;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.Pose;
import net.minecraft.util.Unit;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.util.valueproviders.IntProvider;

public class TryToSniff
{
    private static final IntProvider SNIFF_COOLDOWN;
    
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.IS_SNIFFING), instance.registered(MemoryModuleType.WALK_TARGET), instance.absent(MemoryModuleType.SNIFF_COOLDOWN), instance.present(MemoryModuleType.NEAREST_ATTACKABLE), instance.absent(MemoryModuleType.DISTURBANCE_LOCATION)).apply(instance, (memoryAccessor, memoryAccessor1, memoryAccessor2, memoryAccessor3, memoryAccessor4) -> (level, entity, gameTime) -> {
            memoryAccessor.set(Unit.INSTANCE);
            memoryAccessor2.setWithExpiry(Unit.INSTANCE, TryToSniff.SNIFF_COOLDOWN.sample(level.getRandom()));
            memoryAccessor1.erase();
            entity.setPose(Pose.SNIFFING);
            return 1;
        }));
    }
    
    static {
        SNIFF_COOLDOWN = UniformInt.of(100, 200);
    }
}
