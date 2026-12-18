package net.minecraft.gametest.framework;

import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class FunctionGameTestInstance$$Lambda implements BiFunction {
   private FunctionGameTestInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FunctionGameTestInstance((ResourceKey<Consumer<GameTestHelper>>)var1, (TestData<Holder<TestEnvironmentDefinition>>)var2);
   }
}
