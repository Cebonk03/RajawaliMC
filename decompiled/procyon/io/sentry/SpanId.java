// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.UUID;
import io.sentry.util.Objects;
import org.jetbrains.annotations.NotNull;

public final class SpanId
{
    public static final SpanId EMPTY_ID;
    @NotNull
    private final String value;
    
    public SpanId(@NotNull final String value) {
        this.value = Objects.requireNonNull(value, "value is required");
    }
    
    public SpanId() {
        this(UUID.randomUUID());
    }
    
    private SpanId(@NotNull final UUID uuid) {
        this(uuid.toString().replace("-", "").substring(0, 16));
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final SpanId spanId = (SpanId)o;
        return this.value.equals(spanId.value);
    }
    
    @Override
    public int hashCode() {
        return this.value.hashCode();
    }
    
    @Override
    public String toString() {
        return this.value;
    }
    
    static {
        EMPTY_ID = new SpanId(new UUID(0L, 0L).toString());
    }
}
