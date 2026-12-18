package net.minecraft.world.item.crafting;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;

// $VF: synthetic class
final class ShapedRecipe$Serializer$$Lambda implements StreamDecoder {
   private ShapedRecipe$Serializer$$Lambda() {
   }

   @Override
   public Object decode(Object var1) {
      return ShapedRecipe.Serializer.fromNetwork((RegistryFriendlyByteBuf)var1);
   }
}
