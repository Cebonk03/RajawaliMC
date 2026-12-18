package net.minecraft.network.chat;

import com.mojang.datafixers.util.Function11;
import java.util.Optional;

// $VF: synthetic class
final class Style$Serializer$$Lambda implements Function11 {
   private Style$Serializer$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9, Object var10, Object var11
   ) {
      return Style.create(
         (Optional<TextColor>)var1,
         (Optional<Integer>)var2,
         (Optional<Boolean>)var3,
         (Optional<Boolean>)var4,
         (Optional<Boolean>)var5,
         (Optional<Boolean>)var6,
         (Optional<Boolean>)var7,
         (Optional<ClickEvent>)var8,
         (Optional<HoverEvent>)var9,
         (Optional<String>)var10,
         (Optional<FontDescription>)var11
      );
   }
}
