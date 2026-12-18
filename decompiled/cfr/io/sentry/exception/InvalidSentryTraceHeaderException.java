/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.exception;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class InvalidSentryTraceHeaderException
extends Exception {
    private static final long serialVersionUID = 1L;
    @NotNull
    private final String sentryTraceHeader;
    private static transient /* synthetic */ String lywAvbgBXy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public InvalidSentryTraceHeaderException(@NotNull String sentryTraceHeader) {
        this(sentryTraceHeader, null);
    }

    public InvalidSentryTraceHeaderException(@NotNull String sentryTraceHeader, @Nullable Throwable cause) {
        super("sentry-trace header does not conform to expected format: " + sentryTraceHeader, cause);
        this.sentryTraceHeader = sentryTraceHeader;
    }

    @NotNull
    public String getSentryTraceHeader() {
        return this.sentryTraceHeader;
    }
}

