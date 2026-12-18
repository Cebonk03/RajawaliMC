// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.exception;

import org.jetbrains.annotations.Nullable;

public final class SentryEnvelopeException extends Exception
{
    private static final long serialVersionUID = -8307801916948173232L;
    
    public SentryEnvelopeException(@Nullable final String message) {
        super(message);
    }
}
