// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Iterator;
import java.util.HashMap;
import io.sentry.util.CollectionUtils;
import org.jetbrains.annotations.ApiStatus;
import java.util.Collection;
import java.util.ArrayList;
import org.jetbrains.annotations.TestOnly;
import io.sentry.protocol.SentryId;
import io.sentry.protocol.DebugMeta;
import java.util.Map;
import java.util.List;
import io.sentry.protocol.SentryException;
import io.sentry.protocol.SentryThread;
import org.jetbrains.annotations.Nullable;
import io.sentry.protocol.Message;
import org.jetbrains.annotations.NotNull;
import java.util.Date;

public final class SentryEvent extends SentryBaseEvent implements IUnknownPropertiesConsumer
{
    @NotNull
    private final Date timestamp;
    @Nullable
    private Message message;
    @Nullable
    private String logger;
    @Nullable
    private SentryValues<SentryThread> threads;
    @Nullable
    private SentryValues<SentryException> exception;
    @Nullable
    private SentryLevel level;
    @Nullable
    private String transaction;
    @Nullable
    private List<String> fingerprint;
    @Nullable
    private Map<String, Object> unknown;
    @Nullable
    private Map<String, String> modules;
    @Nullable
    private DebugMeta debugMeta;
    
    SentryEvent(@NotNull final SentryId eventId, @NotNull final Date timestamp) {
        super(eventId);
        this.timestamp = timestamp;
    }
    
    public SentryEvent(@Nullable final Throwable throwable) {
        this();
        this.throwable = throwable;
    }
    
    public SentryEvent() {
        this(new SentryId(), DateUtils.getCurrentDateTime());
    }
    
    @TestOnly
    public SentryEvent(@NotNull final Date timestamp) {
        this(new SentryId(), timestamp);
    }
    
    public Date getTimestamp() {
        return (Date)this.timestamp.clone();
    }
    
    @Nullable
    public Message getMessage() {
        return this.message;
    }
    
    public void setMessage(@Nullable final Message message) {
        this.message = message;
    }
    
    @Nullable
    public String getLogger() {
        return this.logger;
    }
    
    public void setLogger(@Nullable final String logger) {
        this.logger = logger;
    }
    
    @Nullable
    public List<SentryThread> getThreads() {
        if (this.threads != null) {
            return this.threads.getValues();
        }
        return null;
    }
    
    public void setThreads(@Nullable final List<SentryThread> threads) {
        this.threads = new SentryValues<SentryThread>(threads);
    }
    
    @Nullable
    public List<SentryException> getExceptions() {
        return (this.exception == null) ? null : this.exception.getValues();
    }
    
    public void setExceptions(@Nullable final List<SentryException> exception) {
        this.exception = new SentryValues<SentryException>(exception);
    }
    
    @Nullable
    public SentryLevel getLevel() {
        return this.level;
    }
    
    public void setLevel(@Nullable final SentryLevel level) {
        this.level = level;
    }
    
    @Nullable
    public String getTransaction() {
        return this.transaction;
    }
    
    public void setTransaction(@Nullable final String transaction) {
        this.transaction = transaction;
    }
    
    @Nullable
    public List<String> getFingerprints() {
        return this.fingerprint;
    }
    
    public void setFingerprints(@Nullable final List<String> fingerprint) {
        this.fingerprint = ((fingerprint != null) ? new ArrayList<String>(fingerprint) : null);
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
    
    @TestOnly
    @Nullable
    public Map<String, Object> getUnknown() {
        return this.unknown;
    }
    
    @Nullable
    Map<String, String> getModules() {
        return this.modules;
    }
    
    public void setModules(@Nullable final Map<String, String> modules) {
        this.modules = CollectionUtils.newHashMap(modules);
    }
    
    public void setModule(@NotNull final String key, @NotNull final String value) {
        if (this.modules == null) {
            this.modules = new HashMap<String, String>();
        }
        this.modules.put(key, value);
    }
    
    public void removeModule(@NotNull final String key) {
        if (this.modules != null) {
            this.modules.remove(key);
        }
    }
    
    @Nullable
    public String getModule(@NotNull final String key) {
        if (this.modules != null) {
            return this.modules.get(key);
        }
        return null;
    }
    
    @Nullable
    public DebugMeta getDebugMeta() {
        return this.debugMeta;
    }
    
    public void setDebugMeta(@Nullable final DebugMeta debugMeta) {
        this.debugMeta = debugMeta;
    }
    
    public boolean isCrashed() {
        if (this.exception != null) {
            for (final SentryException e : this.exception.getValues()) {
                if (e.getMechanism() != null && e.getMechanism().isHandled() != null && !e.getMechanism().isHandled()) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public boolean isErrored() {
        return this.exception != null && !this.exception.getValues().isEmpty();
    }
}
