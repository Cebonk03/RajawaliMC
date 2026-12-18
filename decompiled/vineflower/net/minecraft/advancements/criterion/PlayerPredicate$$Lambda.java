package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function7;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

// $VF: synthetic class
final class PlayerPredicate$$Lambda implements Function7 {
   private PlayerPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new PlayerPredicate(
         (MinMaxBounds.Ints)var1,
         (GameTypePredicate)var2,
         (List<PlayerPredicate.StatMatcher<?>>)var3,
         (Object2BooleanMap<ResourceKey<Recipe<?>>>)var4,
         (Map<Identifier, PlayerPredicate.AdvancementPredicate>)var5,
         (Optional<EntityPredicate>)var6,
         (Optional<InputPredicate>)var7
      );
   }
}
