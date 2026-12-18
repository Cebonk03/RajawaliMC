/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.transport;

import io.sentry.SentryEnvelope;
import io.sentry.cache.IEnvelopeCache;
import java.util.ArrayList;
import java.util.Iterator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class NoOpEnvelopeCache
implements IEnvelopeCache {
    private static final NoOpEnvelopeCache instance = new NoOpEnvelopeCache();
    private static transient /* synthetic */ String fIebmHaZsI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static NoOpEnvelopeCache getInstance() {
        return instance;
    }

    @Override
    public void store(@NotNull SentryEnvelope envelope, @Nullable Object hint) {
    }

    @Override
    public void discard(@NotNull SentryEnvelope envelope) {
    }

    @Override
    @NotNull
    public Iterator<SentryEnvelope> iterator() {
        return new ArrayList(0).iterator();
    }
}

