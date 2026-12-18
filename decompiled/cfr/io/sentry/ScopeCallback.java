/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.Scope;
import org.jetbrains.annotations.NotNull;

public interface ScopeCallback {
    public void run(@NotNull Scope var1);
}

