/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.ITransaction;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Internal
public interface TransactionFinishedCallback {
    public void execute(@NotNull ITransaction var1);
}

