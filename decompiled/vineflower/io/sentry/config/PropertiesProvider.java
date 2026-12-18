package io.sentry.config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface PropertiesProvider {
   @Nullable
   String getProperty(@NotNull String var1);

   @NotNull
   Map<String, String> getMap(@NotNull String var1);

   @NotNull
   default List<String> getList(@NotNull String property) {
      String value = this.getProperty(property);
      return value != null ? Arrays.asList(value.split(",")) : Collections.emptyList();
   }

   @NotNull
   default String getProperty(@NotNull String property, @NotNull String defaultValue) {
      String result = this.getProperty(property);
      return result != null ? result : defaultValue;
   }

   @Nullable
   default Boolean getBooleanProperty(@NotNull String property) {
      String result = this.getProperty(property);
      return result != null ? Boolean.valueOf(result) : null;
   }

   @Nullable
   default Double getDoubleProperty(@NotNull String property) {
      String result = this.getProperty(property);
      return result != null ? Double.valueOf(result) : null;
   }
}
