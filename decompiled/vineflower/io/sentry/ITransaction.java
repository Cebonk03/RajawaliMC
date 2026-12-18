package io.sentry;

import io.sentry.protocol.Contexts;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryId;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;
import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;

public interface ITransaction extends ISpan {
   void setName(@NotNull String var1);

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
   @ScheduledForRemoval
   void setRequest(@Nullable Request var1);

   @Deprecated
   @Nullable
   @ScheduledForRemoval
   Request getRequest();

   @Deprecated
   @NotNull
   @ScheduledForRemoval
   Contexts getContexts();
}
