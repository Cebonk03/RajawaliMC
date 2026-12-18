package net.minecraft.server.packs;

import java.util.List;
import java.util.function.Function;

// $VF: synthetic class
final class OverlayMetadataSection$OverlayEntry$$Lambda implements Function {
   private final int arg$1;

   private OverlayMetadataSection$OverlayEntry$$Lambda(int var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return OverlayMetadataSection.OverlayEntry.lambda$listCodecForPackType$3(this.arg$1, (List)var1);
   }
}
