package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProvider;

// $VF: synthetic class
final class CopyCustomDataFunction$$Lambda implements Function3 {
   private CopyCustomDataFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new CopyCustomDataFunction((List<LootItemCondition>)var1, (NbtProvider)var2, (List<CopyCustomDataFunction.CopyOperation>)var3);
   }
}
