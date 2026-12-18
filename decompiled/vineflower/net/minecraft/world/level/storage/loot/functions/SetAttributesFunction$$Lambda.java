package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetAttributesFunction$$Lambda implements Function3 {
   private SetAttributesFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SetAttributesFunction((List<LootItemCondition>)var1, (List<SetAttributesFunction.Modifier>)var2, (Boolean)var3);
   }
}
