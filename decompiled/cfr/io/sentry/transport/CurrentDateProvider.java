/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.transport;

import io.sentry.transport.ICurrentDateProvider;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class CurrentDateProvider
implements ICurrentDateProvider {
    private static final ICurrentDateProvider instance = new CurrentDateProvider();
    private static transient /* synthetic */ String LBhbvYdOBD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static ICurrentDateProvider getInstance() {
        return instance;
    }

    private CurrentDateProvider() {
    }

    @Override
    public final long getCurrentTimeMillis() {
        return System.currentTimeMillis();
    }
}

