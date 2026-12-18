package com.mojang.serialization.codecs;

import java.util.function.Function;

// $VF: synthetic class
final class RecordCodecBuilder$Instance$$Lambda implements Function {
   private final RecordCodecBuilder.Instance arg$1;
   private final RecordCodecBuilder arg$2;
   private final RecordCodecBuilder arg$3;
   private final RecordCodecBuilder arg$4;
   private final RecordCodecBuilder arg$5;
   private final RecordCodecBuilder arg$6;

   private RecordCodecBuilder$Instance$$Lambda(
      RecordCodecBuilder.Instance var1,
      RecordCodecBuilder var2,
      RecordCodecBuilder var3,
      RecordCodecBuilder var4,
      RecordCodecBuilder var5,
      RecordCodecBuilder var6
   ) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
      this.arg$5 = var5;
      this.arg$6 = var6;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$ap4$8(this.arg$2, this.arg$3, this.arg$4, this.arg$5, this.arg$6, var1);
   }
}
