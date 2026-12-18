package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetContainerContents$$Lambda implements Function3 {
   private SetContainerContents$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SetContainerContents((List<LootItemCondition>)var1, (ContainerComponentManipulator<?>)var2, (List<LootPoolEntryContainer>)var3);
   }
}
