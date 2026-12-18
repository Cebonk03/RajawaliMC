// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.Nullable;
import io.sentry.protocol.SentryId;

public final class UserFeedback
{
    private final SentryId eventId;
    @Nullable
    private String name;
    @Nullable
    private String email;
    @Nullable
    private String comments;
    
    public UserFeedback(final SentryId eventId) {
        this(eventId, null, null, null);
    }
    
    public UserFeedback(final SentryId eventId, @Nullable final String name, @Nullable final String email, @Nullable final String comments) {
        this.eventId = eventId;
        this.name = name;
        this.email = email;
        this.comments = comments;
    }
    
    public SentryId getEventId() {
        return this.eventId;
    }
    
    @Nullable
    public String getName() {
        return this.name;
    }
    
    public void setName(final String name) {
        this.name = name;
    }
    
    @Nullable
    public String getEmail() {
        return this.email;
    }
    
    public void setEmail(@Nullable final String email) {
        this.email = email;
    }
    
    @Nullable
    public String getComments() {
        return this.comments;
    }
    
    public void setComments(@Nullable final String comments) {
        this.comments = comments;
    }
    
    @Override
    public String toString() {
        return "UserFeedback{eventId=" + this.eventId + ", name='" + this.name + '\'' + ", email='" + this.email + '\'' + ", comments='" + this.comments + '\'' + '}';
    }
}
