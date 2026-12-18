// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.Contexts;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public interface ITransaction extends ISpan
{
    void setName(@NotNull final String p0);
    
    @NotNull
    String getName();
    
    @NotNull
    @TestOnly
    List<Span> getSpans();
    
    @Nullable
    Boolean isSampled();
    
    @Nullable
    Span getLatestActiveSpan();
    
    @NotNull
    SentryId getEventId();
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval
    void setRequest(@Nullable final Request p0);
    
    @Deprecated
    @Nullable
    @ApiStatus.ScheduledForRemoval
    Request getRequest();
    
    @Deprecated
    @NotNull
    @ApiStatus.ScheduledForRemoval
    Contexts getContexts();
}
