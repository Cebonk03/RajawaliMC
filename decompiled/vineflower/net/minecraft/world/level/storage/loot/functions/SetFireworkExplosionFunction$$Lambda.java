package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function6;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetFireworkExplosionFunction$$Lambda implements Function6 {
   private SetFireworkExplosionFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new SetFireworkExplosionFunction(
         (List<LootItemCondition>)var1,
         (Optional<FireworkExplosion.Shape>)var2,
         (Optional<IntList>)var3,
         (Optional<IntList>)var4,
         (Optional<Boolean>)var5,
         (Optional<Boolean>)var6
      );
   }
}
