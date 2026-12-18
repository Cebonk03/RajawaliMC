package io.sentry.protocol;

import io.sentry.IUnknownPropertiesConsumer;
import io.sentry.util.CollectionUtils;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class Browser implements IUnknownPropertiesConsumer {
   public static final String TYPE = "browser";
   @Nullable
   private String name;
   @Nullable
   private String version;
   @Nullable
   private Map<String, @NotNull Object> unknown;

   public Browser() {
   }

   Browser(@NotNull Browser browser) {
      this.name = browser.name;
      this.version = browser.version;
      this.unknown = CollectionUtils.newConcurrentHashMap(browser.unknown);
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
