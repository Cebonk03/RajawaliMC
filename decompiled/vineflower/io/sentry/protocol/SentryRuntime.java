package io.sentry.protocol;

import io.sentry.IUnknownPropertiesConsumer;
import io.sentry.util.CollectionUtils;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class SentryRuntime implements IUnknownPropertiesConsumer {
   public static final String TYPE = "runtime";
   @Nullable
   private String name;
   @Nullable
   private String version;
   @Nullable
   private String rawDescription;
   @Nullable
   private Map<String, @NotNull Object> unknown;

   public SentryRuntime() {
   }

   SentryRuntime(@NotNull SentryRuntime sentryRuntime) {
      this.name = sentryRuntime.name;
      this.version = sentryRuntime.version;
      this.rawDescription = sentryRuntime.rawDescription;
      this.unknown = CollectionUtils.newConcurrentHashMap(sentryRuntime.unknown);
   }

   @Nullable
   public String getName() {
      return this.name;
   }

   public void setName(@Nullable String name) {
      this.name = name;
   }

   @Nullable
   public String getVersion() {
      return this.version;
   }

   public void setVersion(@Nullable String version) {
      this.version = version;
   }

   @Nullable
   public String getRawDescription() {
      return this.rawDescription;
   }

   public void setRawDescription(@Nullable String rawDescription) {
      this.rawDescription = rawDescription;
   }

   @TestOnly
   @Nullable
   Map<String, Object> getUnknown() {
      return this.unknown;
   }

   @Internal
   @Override
   public void acceptUnknownProperties(@NotNull Map<String, Object> unknown) {
      this.unknown = new ConcurrentHashMap<>(unknown);
   }
}
