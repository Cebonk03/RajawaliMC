// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.NotNull;

interface SpanFinishedCallback
{
    void execute(@NotNull final Span p0);
}
