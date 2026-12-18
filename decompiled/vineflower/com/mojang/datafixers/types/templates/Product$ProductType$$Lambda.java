package com.mojang.datafixers.types.templates;

import java.util.function.Supplier;

// $VF: synthetic class
final class Product$ProductType$$Lambda implements Supplier {
   private final Product.ProductType arg$1;
   private final String arg$2;
   private final int arg$3;

   private Product$ProductType$$Lambda(Product.ProductType var1, String var2, int var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$findChoiceType$3(this.arg$2, this.arg$3);
   }
}
