// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.ApiStatus;
import io.sentry.protocol.User;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.Date;

public final class Session
{
    @NotNull
    private final Date started;
    @Nullable
    private Date timestamp;
    @NotNull
    private final AtomicInteger errorCount;
    @Nullable
    private final String distinctId;
    @Nullable
    private final UUID sessionId;
    @Nullable
    private Boolean init;
    @NotNull
    private State status;
    @Nullable
    private Long sequence;
    @Nullable
    private Double duration;
    @Nullable
    private final String ipAddress;
    @Nullable
    private String userAgent;
    @Nullable
    private final String environment;
    @NotNull
    private final String release;
    @NotNull
    private final Object sessionLock;
    
    public Session(@NotNull final State status, @NotNull final Date started, @Nullable final Date timestamp, final int errorCount, @Nullable final String distinctId, @Nullable final UUID sessionId, @Nullable final Boolean init, @Nullable final Long sequence, @Nullable final Double duration, @Nullable final String ipAddress, @Nullable final String userAgent, @Nullable final String environment, @NotNull final String release) {
        this.sessionLock = new Object();
        this.status = status;
        this.started = started;
        this.timestamp = timestamp;
        this.errorCount = new AtomicInteger(errorCount);
        this.distinctId = distinctId;
        this.sessionId = sessionId;
        this.init = init;
        this.sequence = sequence;
        this.duration = duration;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.environment = environment;
        this.release = release;
    }
    
    public Session(@Nullable final String distinctId, @Nullable final User user, @Nullable final String environment, @NotNull final String release) {
        this(State.Ok, DateUtils.getCurrentDateTime(), DateUtils.getCurrentDateTime(), 0, distinctId, UUID.randomUUID(), true, null, null, (user != null) ? user.getIpAddress() : null, null, environment, release);
    }
    
    @Nullable
    public Date getStarted() {
        if (this.started == null) {
            return null;
        }
        return (Date)this.started.clone();
    }
    
    @Nullable
    public String getDistinctId() {
        return this.distinctId;
    }
    
    @Nullable
    public UUID getSessionId() {
        return this.sessionId;
    }
    
    @Nullable
    public String getIpAddress() {
        return this.ipAddress;
    }
    
    @Nullable
    public String getUserAgent() {
        return this.userAgent;
    }
    
    @Nullable
    public String getEnvironment() {
        return this.environment;
    }
    
    @NotNull
    public String getRelease() {
        return this.release;
    }
    
    @Nullable
    public Boolean getInit() {
        return this.init;
    }
    
    @ApiStatus.Internal
    public void setInitAsTrue() {
        this.init = true;
    }
    
    public int errorCount() {
        return this.errorCount.get();
    }
    
    @NotNull
    public State getStatus() {
        return this.status;
    }
    
    @Nullable
    public Long getSequence() {
        return this.sequence;
    }
    
    @Nullable
    public Double getDuration() {
        return this.duration;
    }
    
    @Nullable
    public Date getTimestamp() {
        final Date timestampRef = this.timestamp;
        return (timestampRef != null) ? ((Date)timestampRef.clone()) : null;
    }
    
    public void end() {
        this.end(DateUtils.getCurrentDateTime());
    }
    
    public void end(@Nullable final Date timestamp) {
        synchronized (this.sessionLock) {
            this.init = null;
            if (this.status == State.Ok) {
                this.status = State.Exited;
            }
            if (timestamp != null) {
                this.timestamp = timestamp;
            }
            else {
                this.timestamp = DateUtils.getCurrentDateTime();
            }
            if (this.timestamp != null) {
                this.duration = this.calculateDurationTime(this.timestamp);
                this.sequence = this.getSequenceTimestamp(this.timestamp);
            }
        }
    }
    
    private double calculateDurationTime(@NotNull final Date timestamp) {
        final long diff = Math.abs(timestamp.getTime() - this.started.getTime());
        return diff / 1000.0;
    }
    
    public boolean update(@Nullable final State status, @Nullable final String userAgent, final boolean addErrorsCount) {
        synchronized (this.sessionLock) {
            boolean sessionHasBeenUpdated = false;
            if (status != null) {
                this.status = status;
                sessionHasBeenUpdated = true;
            }
            if (userAgent != null) {
                this.userAgent = userAgent;
                sessionHasBeenUpdated = true;
            }
            if (addErrorsCount) {
                this.errorCount.addAndGet(1);
                sessionHasBeenUpdated = true;
            }
            if (sessionHasBeenUpdated) {
                this.init = null;
                this.timestamp = DateUtils.getCurrentDateTime();
                if (this.timestamp != null) {
                    this.sequence = this.getSequenceTimestamp(this.timestamp);
                }
            }
            return sessionHasBeenUpdated;
        }
    }
    
    private long getSequenceTimestamp(@NotNull final Date timestamp) {
        long sequence = timestamp.getTime();
        if (sequence < 0L) {
            sequence = Math.abs(sequence);
        }
        return sequence;
    }
    
    @NotNull
    public Session clone() {
        return new Session(this.status, this.started, this.timestamp, this.errorCount.get(), this.distinctId, this.sessionId, this.init, this.sequence, this.duration, this.ipAddress, this.userAgent, this.environment, this.release);
    }
    
    public enum State
    {
        Ok, 
        Exited, 
        Crashed, 
        Abnormal;
    }
}
