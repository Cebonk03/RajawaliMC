package io.papermc.paper.configuration.serializer.collection;

import com.google.common.collect.Table;
import java.util.function.BiConsumer;

// $VF: synthetic class
final class TableSerializer$$Lambda implements BiConsumer {
   private final Table arg$1;
   private final Object arg$2;

   private TableSerializer$$Lambda(Table var1, Object var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1, Object var2) {
      TableSerializer.lambda$deserialize0$0(this.arg$1, this.arg$2, var1, var2);
   }
}
