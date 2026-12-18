package io.sentry;

import java.util.Date;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface ISpan {
   @NotNull
   ISpan startChild(@NotNull String var1);

   @Internal
   @NotNull
   ISpan startChild(@NotNull String var1, @Nullable String var2, @Nullable Date var3);

   @NotNull
   ISpan startChild(@NotNull String var1, @Nullable String var2);

   @NotNull
   SentryTraceHeader toSentryTrace();

   @Nullable
   @Experimental
   TraceState traceState();

   @Nullable
   @Experimental
   TraceStateHeader toTraceStateHeader();

   void finish();

   void finish(@Nullable SpanStatus var1);

   void setOperation(@NotNull String var1);

   @NotNull
   String getOperation();

   void setDescription(@Nullable String var1);

   @Nullable
   String getDescription();

   void setStatus(@Nullable SpanStatus var1);

   @Nullable
   SpanStatus getStatus();

   void setThrowable(@Nullable Throwable var1);

   @Nullable
   Throwable getThrowable();

   @NotNull
   SpanContext getSpanContext();

   void setTag(@NotNull String var1, @NotNull String var2);

   @Nullable
   String getTag(@NotNull String var1);

   boolean isFinished();

   void setData(@NotNull String var1, @NotNull Object var2);

   @Nullable
   Object getData(@NotNull String var1);
}
