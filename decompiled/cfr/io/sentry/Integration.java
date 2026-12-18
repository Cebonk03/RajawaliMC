/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.IHub;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.NotNull;

public interface Integration {
    public void register(@NotNull IHub var1, @NotNull SentryOptions var2);
}

