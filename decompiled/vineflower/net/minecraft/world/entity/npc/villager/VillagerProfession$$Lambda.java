package net.minecraft.world.entity.npc.villager;

import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class VillagerProfession$$Lambda implements Predicate {
   private final ResourceKey arg$1;

   private VillagerProfession$$Lambda(ResourceKey var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return VillagerProfession.lambda$register$4(this.arg$1, (Holder)var1);
   }
}
