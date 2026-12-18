package net.minecraft.gametest.framework;

import java.util.function.Function;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class BlockBasedTestInstance$$Lambda implements Function {
   private BlockBasedTestInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new BlockBasedTestInstance((TestData<Holder<TestEnvironmentDefinition>>)var1);
   }
}
