/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import java.io.File;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Attachment {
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
    private String attachmentType = "event.attachment";
    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";
    private static final String DEFAULT_ATTACHMENT_TYPE = "event.attachment";
    private static transient /* synthetic */ String XCnWmCFMrQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Attachment(@NotNull byte[] bytes, @NotNull String filename) {
        this(bytes, filename, DEFAULT_CONTENT_TYPE);
    }

    public Attachment(@NotNull byte[] bytes, @NotNull String filename, @NotNull String contentType) {
        this(bytes, filename, contentType, false);
    }

    public Attachment(@NotNull byte[] bytes, @NotNull String filename, @NotNull String contentType, boolean addToTransactions) {
        this.bytes = bytes;
        this.filename = filename;
        this.contentType = contentType;
        this.addToTransactions = addToTransactions;
    }

    public Attachment(@NotNull String pathname) {
        this(pathname, new File(pathname).getName());
    }

    public Attachment(@NotNull String pathname, @NotNull String filename) {
        this(pathname, filename, DEFAULT_CONTENT_TYPE);
    }

    public Attachment(@NotNull String pathname, @NotNull String filename, @NotNull String contentType) {
        this(pathname, filename, contentType, false);
    }

    public Attachment(@NotNull String pathname, @NotNull String filename, @NotNull String contentType, boolean addToTransactions) {
        this.pathname = pathname;
        this.filename = filename;
        this.contentType = contentType;
        this.addToTransactions = addToTransactions;
    }

    public Attachment(@NotNull String pathname, @NotNull String filename, @NotNull String contentType, boolean addToTransactions, @Nullable String attachmentType) {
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

