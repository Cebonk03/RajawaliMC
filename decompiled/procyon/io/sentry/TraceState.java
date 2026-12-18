// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Map;
import io.sentry.protocol.User;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public final class TraceState
{
    @NotNull
    private SentryId traceId;
    @NotNull
    private String publicKey;
    @Nullable
    private String release;
    @Nullable
    private String environment;
    @Nullable
    private TraceStateUser user;
    @Nullable
    private String transaction;
    
    TraceState(@NotNull final SentryId traceId, @NotNull final String publicKey) {
        this(traceId, publicKey, null, null, null, null);
    }
    
    TraceState(@NotNull final SentryId traceId, @NotNull final String publicKey, @Nullable final String release, @Nullable final String environment, @Nullable final TraceStateUser user, @Nullable final String transaction) {
        this.traceId = traceId;
        this.publicKey = publicKey;
        this.release = release;
        this.environment = environment;
        this.user = user;
        this.transaction = transaction;
    }
    
    TraceState(@NotNull final ITransaction transaction, @Nullable final User user, @NotNull final SentryOptions sentryOptions) {
        this(transaction.getSpanContext().getTraceId(), new Dsn(sentryOptions.getDsn()).getPublicKey(), sentryOptions.getRelease(), sentryOptions.getEnvironment(), (user != null) ? new TraceStateUser(user) : null, transaction.getName());
    }
    
    @NotNull
    public SentryId getTraceId() {
        return this.traceId;
    }
    
    @NotNull
    public String getPublicKey() {
        return this.publicKey;
    }
    
    @Nullable
    public String getRelease() {
        return this.release;
    }
    
    @Nullable
    public String getEnvironment() {
        return this.environment;
    }
    
    @Nullable
    public TraceStateUser getUser() {
        return this.user;
    }
    
    @Nullable
    public String getTransaction() {
        return this.transaction;
    }
    
    static final class TraceStateUser
    {
        @Nullable
        private String id;
        @Nullable
        private String segment;
        
        TraceStateUser(@Nullable final String id, @Nullable final String segment) {
            this.id = id;
            this.segment = segment;
        }
        
        public TraceStateUser(@Nullable final User protocolUser) {
            if (protocolUser != null) {
                this.id = protocolUser.getId();
                this.segment = getSegment(protocolUser);
            }
        }
        
        @Nullable
        private static String getSegment(@NotNull final User user) {
            final Map<String, String> others = user.getOthers();
            if (others != null) {
                return others.get("segment");
            }
            return null;
        }
        
        @Nullable
        public String getId() {
            return this.id;
        }
        
        @Nullable
        public String getSegment() {
            return this.segment;
        }
    }
}
