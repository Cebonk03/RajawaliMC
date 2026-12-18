package io.papermc.paper.configuration;

import io.papermc.paper.configuration.transformation.Transformations;
import java.util.function.Consumer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.transformation.ConfigurationTransformation.Builder;

// $VF: synthetic class
final class PaperConfigurations$$Lambda implements Consumer {
   private final Builder arg$1;
   private final Configurations.ContextMap arg$2;
   private final ConfigurationNode arg$3;

   private PaperConfigurations$$Lambda(Builder var1, Configurations.ContextMap var2, ConfigurationNode var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public void accept(Object var1) {
      PaperConfigurations.lambda$applyDefaultsAwareWorldConfigTransformations$7(this.arg$1, this.arg$2, this.arg$3, (Transformations.DefaultsAware)var1);
   }
}
