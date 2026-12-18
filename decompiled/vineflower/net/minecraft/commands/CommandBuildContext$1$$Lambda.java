package net.minecraft.commands;

import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlagSet;

// $VF: synthetic class
final class CommandBuildContext$1$$Lambda implements Function {
   private final FeatureFlagSet arg$1;

   private CommandBuildContext$1$$Lambda(FeatureFlagSet var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return <unrepresentable>.lambda$lookup$0(this.arg$1, (HolderLookup.RegistryLookup)var1);
   }
}
