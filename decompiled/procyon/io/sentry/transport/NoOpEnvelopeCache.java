// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.transport;

import java.util.ArrayList;
import java.util.Iterator;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryEnvelope;
import io.sentry.cache.IEnvelopeCache;

public final class NoOpEnvelopeCache implements IEnvelopeCache
{
    private static final NoOpEnvelopeCache instance;
    
    public static NoOpEnvelopeCache getInstance() {
        return NoOpEnvelopeCache.instance;
    }
    
    @Override
    public void store(@NotNull final SentryEnvelope envelope, @Nullable final Object hint) {
    }
    
    @Override
    public void discard(@NotNull final SentryEnvelope envelope) {
    }
    
    @NotNull
    @Override
    public Iterator<SentryEnvelope> iterator() {
        return new ArrayList<SentryEnvelope>(0).iterator();
    }
    
    static {
        instance = new NoOpEnvelopeCache();
    }
}
