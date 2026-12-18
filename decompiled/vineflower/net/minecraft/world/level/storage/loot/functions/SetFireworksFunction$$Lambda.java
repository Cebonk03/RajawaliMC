package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetFireworksFunction$$Lambda implements Function3 {
   private SetFireworksFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SetFireworksFunction((List<LootItemCondition>)var1, (Optional<ListOperation.StandAlone<FireworkExplosion>>)var2, (Optional<Integer>)var3);
   }
}
