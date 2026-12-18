package io.papermc.paper.configuration;

import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;

// $VF: synthetic class
final class NestedSetting$Factory$$Lambda implements NodeResolver {
   private final Object[] arg$1;

   private NestedSetting$Factory$$Lambda(Object[] var1) {
      this.arg$1 = var1;
   }

   @Override
   public ConfigurationNode resolve(ConfigurationNode var1) {
      return NestedSetting.Factory.lambda$make$0(this.arg$1, var1);
   }
}
