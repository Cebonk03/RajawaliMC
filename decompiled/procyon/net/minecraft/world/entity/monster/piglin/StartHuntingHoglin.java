// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.piglin;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import java.util.function.Predicate;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.OneShot;

public class StartHuntingHoglin
{
    public static OneShot<Piglin> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN), instance.absent(MemoryModuleType.ANGRY_AT), instance.absent(MemoryModuleType.HUNTED_RECENTLY), instance.registered(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS)).apply(instance, (nearestVisibleHuntableHoglin, angryAt, huntedRecently, nearestVisibleAdultPiglins) -> (level, piglin, gameTime) -> {
            if (!piglin.isBaby() && !instance.tryGet(nearestVisibleAdultPiglins).map(adultPiglin -> adultPiglin.stream().anyMatch(StartHuntingHoglin::hasHuntedRecently)).isPresent()) {
                final Hoglin hoglin = instance.get(nearestVisibleHuntableHoglin);
                PiglinAi.setAngerTarget(level, piglin, hoglin);
                PiglinAi.dontKillAnyMoreHoglinsForAWhile(piglin);
                PiglinAi.broadcastAngerTarget(level, piglin, hoglin);
                instance.tryGet(nearestVisibleAdultPiglins).ifPresent(adultPiglin -> adultPiglin.forEach(PiglinAi::dontKillAnyMoreHoglinsForAWhile));
                return 1;
            }
            else {
                return 0;
            }
        }));
    }
    
    private static boolean hasHuntedRecently(final AbstractPiglin piglin) {
        return piglin.getBrain().hasMemoryValue(MemoryModuleType.HUNTED_RECENTLY);
    }
}
