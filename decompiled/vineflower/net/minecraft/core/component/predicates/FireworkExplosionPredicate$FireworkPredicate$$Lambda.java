package net.minecraft.core.component.predicates;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.world.item.component.FireworkExplosion;

// $VF: synthetic class
final class FireworkExplosionPredicate$FireworkPredicate$$Lambda implements Function3 {
   private FireworkExplosionPredicate$FireworkPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new FireworkExplosionPredicate.FireworkPredicate((Optional<FireworkExplosion.Shape>)var1, (Optional<Boolean>)var2, (Optional<Boolean>)var3);
   }
}
