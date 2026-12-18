package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function6;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class ExplorationMapFunction$$Lambda implements Function6 {
   private ExplorationMapFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new ExplorationMapFunction(
         (List<LootItemCondition>)var1, (TagKey<Structure>)var2, (Holder<MapDecorationType>)var3, (Byte)var4, (Integer)var5, (Boolean)var6
      );
   }
}
