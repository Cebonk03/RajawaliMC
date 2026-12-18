/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.transport;

import io.sentry.SentryEnvelope;
import io.sentry.transport.ITransport;
import java.io.IOException;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class NoOpTransport
implements ITransport {
    private static final NoOpTransport instance = new NoOpTransport();
    private static transient /* synthetic */ String ngNdPHnOJh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @NotNull
    public static NoOpTransport getInstance() {
        return instance;
    }

    private NoOpTransport() {
    }

    @Override
    public void send(@NotNull SentryEnvelope envelope, @Nullable Object hint) throws IOException {
    }

    @Override
    public void flush(long timeoutMillis) {
    }

    @Override
    public void close() throws IOException {
    }
}

