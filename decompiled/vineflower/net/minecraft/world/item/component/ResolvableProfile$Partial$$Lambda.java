package net.minecraft.world.item.component;

import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import java.util.UUID;

// $VF: synthetic class
final class ResolvableProfile$Partial$$Lambda implements Function3 {
   private ResolvableProfile$Partial$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ResolvableProfile.Partial((Optional<String>)var1, (Optional<UUID>)var2, (PropertyMap)var3);
   }
}
