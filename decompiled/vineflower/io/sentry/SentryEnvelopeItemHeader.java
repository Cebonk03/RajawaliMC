package io.sentry;

import io.sentry.util.Objects;
import java.util.concurrent.Callable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class SentryEnvelopeItemHeader {
   @Nullable
   private final String contentType;
   @Nullable
   private final String fileName;
   @NotNull
   private final SentryItemType type;
   private final int length;
   @Nullable
   private final Callable<Integer> getLength;
   @Nullable
   private final String attachmentType;

   @NotNull
   public SentryItemType getType() {
      return this.type;
   }

   public int getLength() {
      if (this.getLength != null) {
         try {
            return this.getLength.call();
         } catch (Exception ignored) {
            return -1;
         }
      } else {
         return this.length;
      }
   }

   @Nullable
   public String getContentType() {
      return this.contentType;
   }

   @Nullable
   public String getFileName() {
      return this.fileName;
   }

   SentryEnvelopeItemHeader(@NotNull SentryItemType type, int length, @Nullable String contentType, @Nullable String fileName, @Nullable String attachmentType) {
      this.type = Objects.requireNonNull(type, "type is required");
      this.contentType = contentType;
      this.length = length;
      this.fileName = fileName;
      this.getLength = null;
      this.attachmentType = attachmentType;
   }

   SentryEnvelopeItemHeader(
      @NotNull SentryItemType type,
      @Nullable Callable<Integer> getLength,
      @Nullable String contentType,
      @Nullable String fileName,
      @Nullable String attachmentType
   ) {
      this.type = Objects.requireNonNull(type, "type is required");
      this.contentType = contentType;
      this.length = -1;
      this.fileName = fileName;
      this.getLength = getLength;
      this.attachmentType = attachmentType;
   }

   SentryEnvelopeItemHeader(@NotNull SentryItemType type, @Nullable Callable<Integer> getLength, @Nullable String contentType, @Nullable String fileName) {
      this(type, getLength, contentType, fileName, null);
   }

   @Nullable
   public String getAttachmentType() {
      return this.attachmentType;
   }
}
