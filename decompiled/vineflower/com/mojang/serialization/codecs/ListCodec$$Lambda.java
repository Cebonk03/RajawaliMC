package com.mojang.serialization.codecs;

import java.util.function.Consumer;

// $VF: synthetic class
final class ListCodec$$Lambda implements Consumer {
   private final ListCodec.DecoderState arg$1;

   private ListCodec$$Lambda(ListCodec.DecoderState var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.accept(var1);
   }
}
