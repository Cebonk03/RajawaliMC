package net.kyori.adventure.text.logger.slf4j;

import java.util.function.Function;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.slf4j.Logger;

@Internal
public interface ComponentLoggerProvider {
   @NotNull
   ComponentLogger logger(@NotNull final ComponentLoggerProvider.LoggerHelper helper, @NotNull final String name);

   @NonExtendable
   interface LoggerHelper {
      @NotNull
      Function<Component, String> plainSerializer();

      @NotNull
      ComponentLogger delegating(@NotNull final Logger base, @NotNull final Function<Component, String> serializer);
   }
}
