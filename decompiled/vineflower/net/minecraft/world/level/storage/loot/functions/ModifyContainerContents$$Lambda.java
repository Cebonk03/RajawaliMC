package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class ModifyContainerContents$$Lambda implements Function3 {
   private ModifyContainerContents$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ModifyContainerContents((List<LootItemCondition>)var1, (ContainerComponentManipulator<?>)var2, (LootItemFunction)var3);
   }
}
