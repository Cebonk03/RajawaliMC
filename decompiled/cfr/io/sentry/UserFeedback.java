/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.Nullable;

public final class UserFeedback {
    private final SentryId eventId;
    @Nullable
    private String name;
    @Nullable
    private String email;
    @Nullable
    private String comments;
    private static transient /* synthetic */ String WHVZCbZBJK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public UserFeedback(SentryId eventId) {
        this(eventId, null, null, null);
    }

    public UserFeedback(SentryId eventId, @Nullable String name, @Nullable String email, @Nullable String comments) {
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

    public void setName(String name) {
        this.name = name;
    }

    @Nullable
    public String getEmail() {
        return this.email;
    }

    public void setEmail(@Nullable String email) {
        this.email = email;
    }

    @Nullable
    public String getComments() {
        return this.comments;
    }

    public void setComments(@Nullable String comments) {
        this.comments = comments;
    }

    public String toString() {
        return "UserFeedback{eventId=" + this.eventId + ", name='" + this.name + '\'' + ", email='" + this.email + '\'' + ", comments='" + this.comments + '\'' + '}';
    }
}

