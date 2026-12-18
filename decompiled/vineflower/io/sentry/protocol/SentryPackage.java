package io.sentry.protocol;

import io.sentry.IUnknownPropertiesConsumer;
import io.sentry.util.Objects;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class SentryPackage implements IUnknownPropertiesConsumer {
   @NotNull
   private String name;
   @NotNull
   private String version;
   @Nullable
   private Map<String, Object> unknown;

   public SentryPackage(@NotNull String name, @NotNull String version) {
      this.name = Objects.requireNonNull(name, "name is required.");
      this.version = Objects.requireNonNull(version, "version is required.");
   }

   @Deprecated
   public SentryPackage() {
      this("", "");
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   public void setName(@NotNull String name) {
      this.name = Objects.requireNonNull(name, "name is required.");
   }

   @NotNull
   public String getVersion() {
      return this.version;
   }

   public void setVersion(@NotNull String version) {
      this.version = Objects.requireNonNull(version, "version is required.");
   }

   @Internal
   @Override
   public void acceptUnknownProperties(@NotNull Map<String, Object> unknown) {
      this.unknown = unknown;
   }
}
