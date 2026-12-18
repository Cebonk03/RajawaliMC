package ca.spottedleaf.dataconverter.minecraft.converters.itemstack;

import java.util.function.Function;

// $VF: synthetic class
final class ConverterEnchantmentsRename$$Lambda implements Function {
   private final Function arg$1;

   private ConverterEnchantmentsRename$$Lambda(Function var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return ConverterEnchantmentsRename.lambda$new$0(this.arg$1, (String)var1);
   }
}
