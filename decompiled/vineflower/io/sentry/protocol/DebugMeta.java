package io.sentry.protocol;

import io.sentry.IUnknownPropertiesConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class DebugMeta implements IUnknownPropertiesConsumer {
   @Nullable
   private SdkInfo sdkInfo;
   @Nullable
   private List<DebugImage> images;
   @Nullable
   private Map<String, Object> unknown;

   @Nullable
   public List<DebugImage> getImages() {
      return this.images;
   }

   public void setImages(@Nullable List<DebugImage> images) {
      this.images = images != null ? new ArrayList<>(images) : null;
   }

   @Nullable
   public SdkInfo getSdkInfo() {
      return this.sdkInfo;
   }

   public void setSdkInfo(@Nullable SdkInfo sdkInfo) {
      this.sdkInfo = sdkInfo;
   }

   @Internal
   @Override
   public void acceptUnknownProperties(@NotNull Map<String, Object> unknown) {
      this.unknown = unknown;
   }
}
