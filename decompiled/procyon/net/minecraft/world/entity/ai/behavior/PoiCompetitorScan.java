// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import java.util.Optional;
import java.util.Iterator;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.core.GlobalPos;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public class PoiCompetitorScan
{
    public static BehaviorControl<Villager> create() {
        return (BehaviorControl<Villager>)BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.JOB_SITE), instance.present(MemoryModuleType.NEAREST_LIVING_ENTITIES)).apply(instance, (jobSite, nearestLivingEntities) -> (level, villager, gameTime) -> {
            final GlobalPos globalPos = instance.get(jobSite);
            level.getPoiManager().getType(globalPos.pos()).ifPresent(poi -> {
                final List<LivingEntity> livingEntities = instance.get(nearestLivingEntities);
                Villager winner = villager;
                livingEntities.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final LivingEntity other = iterator.next();
                    if (other == villager) {
                        continue;
                    }
                    else if (other instanceof final Villager otherVillager) {
                        if (!other.isAlive()) {
                            continue;
                        }
                        else if (!competesForSameJobsite(globalPos, poi, otherVillager)) {
                            continue;
                        }
                        else {
                            winner = selectWinner(winner, otherVillager);
                        }
                    }
                    else {
                        continue;
                    }
                }
                return;
            });
            return 1;
        }));
    }
    
    private static Villager selectWinner(final Villager villagerA, final Villager villagerB) {
        Villager villager;
        Villager villager2;
        if (villagerA.getVillagerXp() > villagerB.getVillagerXp()) {
            villager = villagerA;
            villager2 = villagerB;
        }
        else {
            villager = villagerB;
            villager2 = villagerA;
        }
        villager2.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        return villager;
    }
    
    private static boolean competesForSameJobsite(final GlobalPos jobSitePos, final Holder<PoiType> poiType, final Villager villager) {
        final Optional<GlobalPos> memory = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        return memory.isPresent() && jobSitePos.equals(memory.get()) && hasMatchingProfession(poiType, villager.getVillagerData().profession());
    }
    
    private static boolean hasMatchingProfession(final Holder<PoiType> poiType, final Holder<VillagerProfession> profession) {
        return profession.value().heldJobSite().test(poiType);
    }
}
