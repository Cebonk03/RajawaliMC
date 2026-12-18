package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Armadillo;

public class CraftArmadillo extends CraftAnimals implements Armadillo {
   public CraftArmadillo(CraftServer server, net.minecraft.world.entity.animal.armadillo.Armadillo entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.armadillo.Armadillo getHandle() {
      return (net.minecraft.world.entity.animal.armadillo.Armadillo)super.entity;
   }

   @Override
   public Armadillo.State getState() {
      return Armadillo.State.valueOf(this.getHandle().getState().name());
   }

   @Override
   public void rollUp() {
      this.getHandle().getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true, 80L);
      this.getHandle().rollUp();
   }

   @Override
   public void rollOut() {
      if (this.getHandle().getBrain().getTimeUntilExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY)
         > net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.UNROLLING.animationDuration()) {
         this.getHandle().lastHurtByMob = null;
         this.getHandle()
            .getBrain()
            .setMemoryWithExpiry(
               MemoryModuleType.DANGER_DETECTED_RECENTLY,
               true,
               net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.UNROLLING.animationDuration()
            );
      }
   }
}
