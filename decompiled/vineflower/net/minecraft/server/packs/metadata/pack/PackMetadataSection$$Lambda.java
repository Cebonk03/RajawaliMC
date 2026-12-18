package net.minecraft.server.packs.metadata.pack;

import java.util.function.BiFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.InclusiveRange;

// $VF: synthetic class
final class PackMetadataSection$$Lambda implements BiFunction {
   private PackMetadataSection$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new PackMetadataSection((Component)var1, (InclusiveRange<PackFormat>)var2);
   }
}
