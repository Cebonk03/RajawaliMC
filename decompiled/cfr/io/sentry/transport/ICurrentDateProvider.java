/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.transport;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface ICurrentDateProvider {
    public long getCurrentTimeMillis();
}

