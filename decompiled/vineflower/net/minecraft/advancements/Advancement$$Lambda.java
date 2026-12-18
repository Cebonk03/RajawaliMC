package net.minecraft.advancements;

import java.util.function.BiConsumer;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.ProblemReporter;

// $VF: synthetic class
final class Advancement$$Lambda implements BiConsumer {
   private final ProblemReporter arg$1;
   private final HolderGetter.Provider arg$2;

   private Advancement$$Lambda(ProblemReporter var1, HolderGetter.Provider var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1, Object var2) {
      Advancement.lambda$validate$9(this.arg$1, this.arg$2, (String)var1, (Criterion)var2);
   }
}
