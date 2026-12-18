package net.minecraft.world.entity.decoration.painting;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class PaintingVariant$$Lambda implements Function5 {
   private PaintingVariant$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new PaintingVariant((Integer)var1, (Integer)var2, (Identifier)var3, (Optional<Component>)var4, (Optional<Component>)var5);
   }
}
