package io.sentry.cache;

import io.sentry.SentryEnvelope;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IEnvelopeCache extends Iterable<SentryEnvelope> {
   void store(@NotNull SentryEnvelope var1, @Nullable Object var2);

   default void store(@NotNull SentryEnvelope envelope) {
      this.store(envelope, null);
   }

   void discard(@NotNull SentryEnvelope var1);
}
