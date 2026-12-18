// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Vec3i;
import net.minecraft.core.GlobalPos;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.apache.commons.lang3.mutable.MutableInt;
import net.minecraft.world.entity.LivingEntity;

public class SetHiddenState
{
    private static final int HIDE_TIMEOUT = 300;
    
    public static BehaviorControl<LivingEntity> create(final int stayHiddenSeconds, final int closeEnoughDist) {
        final int i = stayHiddenSeconds * 20;
        final MutableInt mutableInt = new MutableInt(0);
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.HIDING_PLACE), instance.present(MemoryModuleType.HEARD_BELL_TIME)).apply(instance, (hidingPlace, heardBellTime) -> (level, entity, gameTime) -> {
            final long l = instance.get(heardBellTime);
            final boolean flag = l + 300L <= gameTime;
            if (mutableInt.intValue() <= i && !flag) {
                final BlockPos blockPos = instance.get(hidingPlace).pos();
                if (blockPos.closerThan(entity.blockPosition(), closeEnoughDist)) {
                    mutableInt.increment();
                }
                return 1;
            }
            else {
                heardBellTime.erase();
                hidingPlace.erase();
                entity.getBrain().updateActivityFromSchedule(level.environmentAttributes(), level.getGameTime(), entity.position());
                mutableInt.setValue(0);
                return 1;
            }
        }));
    }
}
