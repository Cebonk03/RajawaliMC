package it.unimi.dsi.fastutil.objects;

import java.util.Comparator;

// $VF: synthetic class
final class Object2IntAVLTreeMap$1$$Lambda implements Comparator {
   private final <unrepresentable> arg$1;

   private Object2IntAVLTreeMap$1$$Lambda(<unrepresentable> var1) {
      this.arg$1 = var1;
   }

   @Override
   public int compare(Object var1, Object var2) {
      return this.arg$1.lambda$new$1((Object2IntMap.Entry)var1, (Object2IntMap.Entry)var2);
   }
}
