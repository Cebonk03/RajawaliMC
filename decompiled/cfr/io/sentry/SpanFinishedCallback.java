/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.Span;
import org.jetbrains.annotations.NotNull;

interface SpanFinishedCallback {
    public void execute(@NotNull Span var1);
}

