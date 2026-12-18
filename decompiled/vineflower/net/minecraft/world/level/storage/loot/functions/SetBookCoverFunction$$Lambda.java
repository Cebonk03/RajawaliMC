package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetBookCoverFunction$$Lambda implements Function4 {
   private SetBookCoverFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new SetBookCoverFunction((List<LootItemCondition>)var1, (Optional<Filterable<String>>)var2, (Optional<String>)var3, (Optional<Integer>)var4);
   }
}
