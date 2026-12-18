/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.transport;

import io.sentry.SentryEnvelope;
import java.io.Closeable;
import java.io.IOException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ITransport
extends Closeable {
    public void send(@NotNull SentryEnvelope var1, @Nullable Object var2) throws IOException;

    default public void send(@NotNull SentryEnvelope envelope) throws IOException {
        this.send(envelope, null);
    }

    public void flush(long var1);
}

