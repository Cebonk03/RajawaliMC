package io.sentry;

import java.util.concurrent.Future;
import org.jetbrains.annotations.NotNull;

interface ISentryExecutorService {
   @NotNull
   Future<?> submit(@NotNull Runnable var1);

   void close(long var1);
}
