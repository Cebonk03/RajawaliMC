// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.Nullable;
import java.io.IOException;
import org.jetbrains.annotations.NotNull;
import java.io.InputStream;

public final class NoOpEnvelopeReader implements IEnvelopeReader
{
    private static final NoOpEnvelopeReader instance;
    
    private NoOpEnvelopeReader() {
    }
    
    public static NoOpEnvelopeReader getInstance() {
        return NoOpEnvelopeReader.instance;
    }
    
    @Nullable
    @Override
    public SentryEnvelope read(@NotNull final InputStream stream) throws IOException {
        return null;
    }
    
    static {
        instance = new NoOpEnvelopeReader();
    }
}
