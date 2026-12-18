package io.papermc.paper.adventure.providers;

import net.kyori.adventure.internal.properties.AdventureProperties;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AdventurePropertiesDefaultOverrideProviderImpl implements AdventureProperties.DefaultOverrideProvider {
   @Nullable
   @Override
   public <T> T overrideDefault(AdventureProperties.@NotNull Property<T> property, @Nullable T existingDefault) {
      return (T)(property == AdventureProperties.DEFAULT_FLATTENER_NESTING_LIMIT ? 30 : null);
   }
}
