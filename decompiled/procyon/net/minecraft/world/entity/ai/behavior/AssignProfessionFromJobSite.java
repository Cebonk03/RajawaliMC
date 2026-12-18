// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.VillagerCareerChangeEvent;
import org.bukkit.craftbukkit.entity.CraftVillager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Position;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.core.GlobalPos;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public class AssignProfessionFromJobSite
{
    public static BehaviorControl<Villager> create() {
        return (BehaviorControl<Villager>)BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.POTENTIAL_JOB_SITE), instance.registered(MemoryModuleType.JOB_SITE)).apply(instance, (potentialJobSite, jobSite) -> (level, villager, gameTime) -> {
            final GlobalPos globalPos = instance.get(potentialJobSite);
            if (!villager.assignProfessionWhenSpawned() && !globalPos.pos().closerToCenterThan(villager.position(), 2.0)) {
                return 0;
            }
            else {
                potentialJobSite.erase();
                jobSite.set(globalPos);
                level.broadcastEntityEvent(villager, (byte)14);
                if (!villager.getVillagerData().profession().is(VillagerProfession.NONE)) {
                    return 1;
                }
                else {
                    final MinecraftServer server = level.getServer();
                    final ServerLevel posLevel = server.getLevel(globalPos.dimension());
                    if (posLevel == null) {
                        return 1;
                    }
                    else {
                        final Optional<Holder<PoiType>> poi = posLevel.getPoiManager().getType(globalPos.pos());
                        if (poi.isEmpty()) {
                            return 1;
                        }
                        else {
                            BuiltInRegistries.VILLAGER_PROFESSION.iterator();
                            final Iterator iterator;
                            while (iterator.hasNext()) {
                                final VillagerProfession profession = iterator.next();
                                if (!profession.heldJobSite().test(poi.get())) {
                                    continue;
                                }
                                else {
                                    final VillagerCareerChangeEvent event = CraftEventFactory.callVillagerCareerChangeEvent(villager, CraftVillager.CraftProfession.minecraftToBukkit(profession), VillagerCareerChangeEvent.ChangeReason.EMPLOYED);
                                    if (event.isCancelled()) {
                                        break;
                                    }
                                    else {
                                        villager.setVillagerData(villager.getVillagerData().withProfession(CraftVillager.CraftProfession.bukkitToMinecraftHolder(event.getProfession())));
                                        villager.refreshBrain(level);
                                        break;
                                    }
                                }
                            }
                            return 1;
                        }
                    }
                }
            }
        }));
    }
}
