// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.util.Objects;
import java.util.concurrent.Callable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class SentryEnvelopeItemHeader
{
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
            }
            catch (final Exception ignored) {
                return -1;
            }
        }
        return this.length;
    }
    
    @Nullable
    public String getContentType() {
        return this.contentType;
    }
    
    @Nullable
    public String getFileName() {
        return this.fileName;
    }
    
    SentryEnvelopeItemHeader(@NotNull final SentryItemType type, final int length, @Nullable final String contentType, @Nullable final String fileName, @Nullable final String attachmentType) {
        this.type = Objects.requireNonNull(type, "type is required");
        this.contentType = contentType;
        this.length = length;
        this.fileName = fileName;
        this.getLength = null;
        this.attachmentType = attachmentType;
    }
    
    SentryEnvelopeItemHeader(@NotNull final SentryItemType type, @Nullable final Callable<Integer> getLength, @Nullable final String contentType, @Nullable final String fileName, @Nullable final String attachmentType) {
        this.type = Objects.requireNonNull(type, "type is required");
        this.contentType = contentType;
        this.length = -1;
        this.fileName = fileName;
        this.getLength = getLength;
        this.attachmentType = attachmentType;
    }
    
    SentryEnvelopeItemHeader(@NotNull final SentryItemType type, @Nullable final Callable<Integer> getLength, @Nullable final String contentType, @Nullable final String fileName) {
        this(type, getLength, contentType, fileName, null);
    }
    
    @Nullable
    public String getAttachmentType() {
        return this.attachmentType;
    }
}
