package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetWritableBookPagesFunction$$Lambda implements Function3 {
   private SetWritableBookPagesFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SetWritableBookPagesFunction((List<LootItemCondition>)var1, (List<Filterable<String>>)var2, (ListOperation)var3);
   }
}
