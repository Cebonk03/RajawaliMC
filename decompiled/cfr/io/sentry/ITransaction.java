/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.ISpan;
import io.sentry.Span;
import io.sentry.protocol.Contexts;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryId;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;

public interface ITransaction
extends ISpan {
    public void setName(@NotNull String var1);

    @NotNull
    public String getName();

    @NotNull
    @TestOnly
    public List<Span> getSpans();

    @Nullable
    public Boolean isSampled();

    @Nullable
    public Span getLatestActiveSpan();

    @NotNull
    public SentryId getEventId();

    @Deprecated
    @ApiStatus.ScheduledForRemoval
    public void setRequest(@Nullable Request var1);

    @Deprecated
    @Nullable
    @ApiStatus.ScheduledForRemoval
    public Request getRequest();

    @Deprecated
    @NotNull
    @ApiStatus.ScheduledForRemoval
    public Contexts getContexts();
}

