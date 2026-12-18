package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import org.bukkit.craftbukkit.entity.CraftVillager;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.VillagerCareerChangeEvent;

public class ResetProfession {
   public static BehaviorControl<Villager> create() {
      return BehaviorBuilder.create(
         instance -> instance.group(instance.absent(MemoryModuleType.JOB_SITE))
            .apply(
               instance,
               jobSite -> (level, villager, gameTime) -> {
                  VillagerData villagerData = villager.getVillagerData();
                  boolean flag = !villagerData.profession().is(VillagerProfession.NONE) && !villagerData.profession().is(VillagerProfession.NITWIT);
                  if (flag && villager.getVillagerXp() == 0 && villagerData.level() <= 1) {
                     VillagerCareerChangeEvent event = CraftEventFactory.callVillagerCareerChangeEvent(
                        villager,
                        CraftVillager.CraftProfession.minecraftHolderToBukkit(level.registryAccess().getOrThrow(VillagerProfession.NONE)),
                        VillagerCareerChangeEvent.ChangeReason.LOSING_JOB
                     );
                     if (event.isCancelled()) {
                        return false;
                     }

                     villager.setVillagerData(
                        villager.getVillagerData().withProfession(CraftVillager.CraftProfession.bukkitToMinecraftHolder(event.getProfession()))
                     );
                     villager.refreshBrain(level);
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}
