// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.io.File;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Attachment
{
    @Nullable
    private byte[] bytes;
    @Nullable
    private String pathname;
    @NotNull
    private final String filename;
    @NotNull
    private final String contentType;
    private final boolean addToTransactions;
    @Nullable
    private String attachmentType;
    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";
    private static final String DEFAULT_ATTACHMENT_TYPE = "event.attachment";
    
    public Attachment(@NotNull final byte[] bytes, @NotNull final String filename) {
        this(bytes, filename, "application/octet-stream");
    }
    
    public Attachment(@NotNull final byte[] bytes, @NotNull final String filename, @NotNull final String contentType) {
        this(bytes, filename, contentType, false);
    }
    
    public Attachment(@NotNull final byte[] bytes, @NotNull final String filename, @NotNull final String contentType, final boolean addToTransactions) {
        this.attachmentType = "event.attachment";
        this.bytes = bytes;
        this.filename = filename;
        this.contentType = contentType;
        this.addToTransactions = addToTransactions;
    }
    
    public Attachment(@NotNull final String pathname) {
        this(pathname, new File(pathname).getName());
    }
    
    public Attachment(@NotNull final String pathname, @NotNull final String filename) {
        this(pathname, filename, "application/octet-stream");
    }
    
    public Attachment(@NotNull final String pathname, @NotNull final String filename, @NotNull final String contentType) {
        this(pathname, filename, contentType, false);
    }
    
    public Attachment(@NotNull final String pathname, @NotNull final String filename, @NotNull final String contentType, final boolean addToTransactions) {
        this.attachmentType = "event.attachment";
        this.pathname = pathname;
        this.filename = filename;
        this.contentType = contentType;
        this.addToTransactions = addToTransactions;
    }
    
    public Attachment(@NotNull final String pathname, @NotNull final String filename, @NotNull final String contentType, final boolean addToTransactions, @Nullable final String attachmentType) {
        this.attachmentType = "event.attachment";
        this.pathname = pathname;
        this.filename = filename;
        this.contentType = contentType;
        this.addToTransactions = addToTransactions;
        this.attachmentType = attachmentType;
    }
    
    @Nullable
    public byte[] getBytes() {
        return this.bytes;
    }
    
    @Nullable
    public String getPathname() {
        return this.pathname;
    }
    
    @NotNull
    public String getFilename() {
        return this.filename;
    }
    
    @NotNull
    public String getContentType() {
        return this.contentType;
    }
    
    boolean isAddToTransactions() {
        return this.addToTransactions;
    }
    
    @Nullable
    public String getAttachmentType() {
        return this.attachmentType;
    }
}
