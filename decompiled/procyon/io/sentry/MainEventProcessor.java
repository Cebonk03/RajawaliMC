// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.VisibleForTesting;
import java.io.IOException;
import io.sentry.hints.Cached;
import io.sentry.protocol.SentryException;
import io.sentry.protocol.User;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import io.sentry.protocol.SentryTransaction;
import io.sentry.util.ApplyScopeUtils;
import java.util.List;
import io.sentry.protocol.DebugImage;
import java.util.ArrayList;
import io.sentry.protocol.DebugMeta;
import io.sentry.util.Objects;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;
import java.io.Closeable;

@ApiStatus.Internal
public final class MainEventProcessor implements EventProcessor, Closeable
{
    private static final String DEFAULT_ENVIRONMENT = "production";
    @NotNull
    private final SentryOptions options;
    @NotNull
    private final SentryThreadFactory sentryThreadFactory;
    @NotNull
    private final SentryExceptionFactory sentryExceptionFactory;
    @Nullable
    private final HostnameCache hostnameCache;
    
    MainEventProcessor(@NotNull final SentryOptions options) {
        this(options, options.isAttachServerName() ? new HostnameCache() : null);
    }
    
    MainEventProcessor(@NotNull final SentryOptions options, @Nullable final HostnameCache hostnameCache) {
        this.options = Objects.requireNonNull(options, "The SentryOptions is required.");
        this.hostnameCache = hostnameCache;
        final SentryStackTraceFactory sentryStackTraceFactory = new SentryStackTraceFactory(this.options.getInAppExcludes(), this.options.getInAppIncludes());
        this.sentryExceptionFactory = new SentryExceptionFactory(sentryStackTraceFactory);
        this.sentryThreadFactory = new SentryThreadFactory(sentryStackTraceFactory, this.options);
    }
    
    MainEventProcessor(@NotNull final SentryOptions options, @NotNull final SentryThreadFactory sentryThreadFactory, @NotNull final SentryExceptionFactory sentryExceptionFactory, @NotNull final HostnameCache hostnameCache) {
        this.options = Objects.requireNonNull(options, "The SentryOptions is required.");
        this.sentryThreadFactory = Objects.requireNonNull(sentryThreadFactory, "The SentryThreadFactory is required.");
        this.sentryExceptionFactory = Objects.requireNonNull(sentryExceptionFactory, "The SentryExceptionFactory is required.");
        this.hostnameCache = Objects.requireNonNull(hostnameCache, "The HostnameCache is required");
    }
    
    @NotNull
    @Override
    public SentryEvent process(@NotNull final SentryEvent event, @Nullable final Object hint) {
        this.setCommons(event);
        this.setExceptions(event);
        this.setDebugMeta(event);
        if (this.shouldApplyScopeData(event, hint)) {
            this.processNonCachedEvent(event);
            this.setThreads(event, hint);
        }
        return event;
    }
    
    private void setDebugMeta(@NotNull final SentryEvent event) {
        if (this.options.getProguardUuid() != null) {
            DebugMeta debugMeta = event.getDebugMeta();
            if (debugMeta == null) {
                debugMeta = new DebugMeta();
            }
            if (debugMeta.getImages() == null) {
                debugMeta.setImages(new ArrayList<DebugImage>());
            }
            final List<DebugImage> images = debugMeta.getImages();
            if (images != null) {
                final DebugImage debugImage = new DebugImage();
                debugImage.setType("proguard");
                debugImage.setUuid(this.options.getProguardUuid());
                images.add(debugImage);
                event.setDebugMeta(debugMeta);
            }
        }
    }
    
    private boolean shouldApplyScopeData(@NotNull final SentryBaseEvent event, @Nullable final Object hint) {
        if (ApplyScopeUtils.shouldApplyScopeData(hint)) {
            return true;
        }
        this.options.getLogger().log(SentryLevel.DEBUG, "Event was cached so not applying data relevant to the current app execution/version: %s", event.getEventId());
        return false;
    }
    
    private void processNonCachedEvent(@NotNull final SentryBaseEvent event) {
        this.setRelease(event);
        this.setEnvironment(event);
        this.setServerName(event);
        this.setDist(event);
        this.setSdk(event);
        this.setTags(event);
        this.mergeUser(event);
    }
    
    @NotNull
    @Override
    public SentryTransaction process(@NotNull final SentryTransaction transaction, @Nullable final Object hint) {
        this.setCommons(transaction);
        if (this.shouldApplyScopeData(transaction, hint)) {
            this.processNonCachedEvent(transaction);
        }
        return transaction;
    }
    
    private void setCommons(@NotNull final SentryBaseEvent event) {
        this.setPlatform(event);
    }
    
    private void setPlatform(@NotNull final SentryBaseEvent event) {
        if (event.getPlatform() == null) {
            event.setPlatform("java");
        }
    }
    
    private void setRelease(@NotNull final SentryBaseEvent event) {
        if (event.getRelease() == null) {
            event.setRelease(this.options.getRelease());
        }
    }
    
    private void setEnvironment(@NotNull final SentryBaseEvent event) {
        if (event.getEnvironment() == null) {
            event.setEnvironment((this.options.getEnvironment() != null) ? this.options.getEnvironment() : "production");
        }
    }
    
    private void setServerName(@NotNull final SentryBaseEvent event) {
        if (event.getServerName() == null) {
            event.setServerName(this.options.getServerName());
        }
        if (this.options.isAttachServerName() && this.hostnameCache != null && event.getServerName() == null) {
            event.setServerName(this.hostnameCache.getHostname());
        }
    }
    
    private void setDist(@NotNull final SentryBaseEvent event) {
        if (event.getDist() == null) {
            event.setDist(this.options.getDist());
        }
    }
    
    private void setSdk(@NotNull final SentryBaseEvent event) {
        if (event.getSdk() == null) {
            event.setSdk(this.options.getSdkVersion());
        }
    }
    
    private void setTags(@NotNull final SentryBaseEvent event) {
        if (event.getTags() == null) {
            event.setTags(new HashMap<String, String>(this.options.getTags()));
        }
        else {
            for (final Map.Entry<String, String> item : this.options.getTags().entrySet()) {
                if (!event.getTags().containsKey(item.getKey())) {
                    event.setTag(item.getKey(), item.getValue());
                }
            }
        }
    }
    
    private void mergeUser(@NotNull final SentryBaseEvent event) {
        if (this.options.isSendDefaultPii()) {
            if (event.getUser() == null) {
                final User user = new User();
                user.setIpAddress("{{auto}}");
                event.setUser(user);
            }
            else if (event.getUser().getIpAddress() == null) {
                event.getUser().setIpAddress("{{auto}}");
            }
        }
    }
    
    private void setExceptions(@NotNull final SentryEvent event) {
        final Throwable throwable = event.getThrowableMechanism();
        if (throwable != null) {
            event.setExceptions(this.sentryExceptionFactory.getSentryExceptions(throwable));
        }
    }
    
    private void setThreads(@NotNull final SentryEvent event, @Nullable final Object hint) {
        if (event.getThreads() == null) {
            List<Long> mechanismThreadIds = null;
            final List<SentryException> eventExceptions = event.getExceptions();
            if (eventExceptions != null && !eventExceptions.isEmpty()) {
                for (final SentryException item : eventExceptions) {
                    if (item.getMechanism() != null && item.getThreadId() != null) {
                        if (mechanismThreadIds == null) {
                            mechanismThreadIds = new ArrayList<Long>();
                        }
                        mechanismThreadIds.add(item.getThreadId());
                    }
                }
            }
            if (this.options.isAttachThreads()) {
                event.setThreads(this.sentryThreadFactory.getCurrentThreads(mechanismThreadIds));
            }
            else if (this.options.isAttachStacktrace() && (eventExceptions == null || eventExceptions.isEmpty()) && !this.isCachedHint(hint)) {
                event.setThreads(this.sentryThreadFactory.getCurrentThread());
            }
        }
    }
    
    private boolean isCachedHint(@Nullable final Object hint) {
        return hint instanceof Cached;
    }
    
    @Override
    public void close() throws IOException {
        if (this.hostnameCache != null) {
            this.hostnameCache.close();
        }
    }
    
    boolean isClosed() {
        return this.hostnameCache == null || this.hostnameCache.isClosed();
    }
    
    @VisibleForTesting
    @Nullable
    HostnameCache getHostnameCache() {
        return this.hostnameCache;
    }
}
