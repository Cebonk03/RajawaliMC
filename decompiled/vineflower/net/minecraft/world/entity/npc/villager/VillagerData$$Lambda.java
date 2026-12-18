package net.minecraft.world.entity.npc.villager;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class VillagerData$$Lambda implements Function3 {
   private VillagerData$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new VillagerData((Holder<VillagerType>)var1, (Holder<VillagerProfession>)var2, (Integer)var3);
   }
}
