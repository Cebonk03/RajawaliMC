package io.sentry;

import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public interface IUnknownPropertiesConsumer {
   void acceptUnknownProperties(@NotNull Map<String, Object> var1);
}
