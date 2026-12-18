package io.sentry;

import io.sentry.util.Objects;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;

public final class SpanId {
   public static final SpanId EMPTY_ID = new SpanId(new UUID(0L, 0L).toString());
   @NotNull
   private final String value;

   public SpanId(@NotNull String value) {
      this.value = Objects.requireNonNull(value, "value is required");
   }

   public SpanId() {
      this(UUID.randomUUID());
   }

   private SpanId(@NotNull UUID uuid) {
      this(uuid.toString().replace("-", "").substring(0, 16));
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         SpanId spanId = (SpanId)o;
         return this.value.equals(spanId.value);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.value.hashCode();
   }

   @Override
   public String toString() {
      return this.value;
   }
}
