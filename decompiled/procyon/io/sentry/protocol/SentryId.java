// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.UUID;

public final class SentryId
{
    @NotNull
    private final UUID uuid;
    public static final SentryId EMPTY_ID;
    
    public SentryId() {
        this((UUID)null);
    }
    
    public SentryId(@Nullable UUID uuid) {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
        this.uuid = uuid;
    }
    
    public SentryId(@NotNull final String sentryIdString) {
        this.uuid = this.fromStringSentryId(sentryIdString);
    }
    
    @Override
    public String toString() {
        return this.uuid.toString().replace("-", "");
    }
    
    @Override
    public boolean equals(@Nullable final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final SentryId sentryId = (SentryId)o;
        return this.uuid.compareTo(sentryId.uuid) == 0;
    }
    
    @Override
    public int hashCode() {
        return this.uuid.hashCode();
    }
    
    @NotNull
    private UUID fromStringSentryId(@NotNull String sentryIdString) {
        if (sentryIdString.length() == 32) {
            sentryIdString = new StringBuilder(sentryIdString).insert(8, "-").insert(13, "-").insert(18, "-").insert(23, "-").toString();
        }
        if (sentryIdString.length() != 36) {
            throw new IllegalArgumentException("String representation of SentryId has either 32 (UUID no dashes) or 36 characters long (completed UUID). Received: " + sentryIdString);
        }
        return UUID.fromString(sentryIdString);
    }
    
    static {
        EMPTY_ID = new SentryId(new UUID(0L, 0L));
    }
}
