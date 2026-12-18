package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import org.bukkit.craftbukkit.entity.CraftVillager;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.VillagerCareerChangeEvent;

public class AssignProfessionFromJobSite {
   public static BehaviorControl<Villager> create() {
      return BehaviorBuilder.create(
         instance -> instance.group(instance.present(MemoryModuleType.POTENTIAL_JOB_SITE), instance.registered(MemoryModuleType.JOB_SITE))
            .apply(
               instance,
               (potentialJobSite, jobSite) -> (level, villager, gameTime) -> {
                  GlobalPos globalPos = instance.get(potentialJobSite);
                  if (!villager.assignProfessionWhenSpawned() && !globalPos.pos().closerToCenterThan(villager.position(), 2.0)) {
                     return false;
                  }

                  potentialJobSite.erase();
                  jobSite.set(globalPos);
                  level.broadcastEntityEvent(villager, (byte)14);
                  if (!villager.getVillagerData().profession().is(VillagerProfession.NONE)) {
                     return true;
                  }

                  MinecraftServer server = level.getServer();
                  ServerLevel posLevel = server.getLevel(globalPos.dimension());
                  if (posLevel == null) {
                     return true;
                  }

                  Optional<Holder<PoiType>> poi = posLevel.getPoiManager().getType(globalPos.pos());
                  if (poi.isEmpty()) {
                     return true;
                  }

                  for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
                     if (profession.heldJobSite().test(poi.get())) {
                        VillagerCareerChangeEvent event = CraftEventFactory.callVillagerCareerChangeEvent(
                           villager, CraftVillager.CraftProfession.minecraftToBukkit(profession), VillagerCareerChangeEvent.ChangeReason.EMPLOYED
                        );
                        if (!event.isCancelled()) {
                           villager.setVillagerData(
                              villager.getVillagerData().withProfession(CraftVillager.CraftProfession.bukkitToMinecraftHolder(event.getProfession()))
                           );
                           villager.refreshBrain(level);
                        }
                        break;
                     }
                  }

                  return true;
               }
            )
      );
   }
}
