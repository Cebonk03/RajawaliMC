// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.sentry;

import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.LogManager;
import io.sentry.SentryLevel;
import io.sentry.Breadcrumb;
import io.sentry.Sentry;
import com.google.common.reflect.TypeToken;
import java.util.Map;
import io.sentry.protocol.User;
import io.sentry.protocol.Message;
import io.sentry.SentryEvent;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.Filter;
import com.google.gson.Gson;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;

public class UniverseSentryApprender extends AbstractAppender
{
    private static final Logger logger;
    private static final Gson GSON;
    
    public UniverseSentryApprender() {
        super("UniverseSentryAdapter", new SentryFilter(), null);
    }
    
    @Override
    public void append(final LogEvent logEvent) {
        if (logEvent.getThrown() != null && logEvent.getLevel().isMoreSpecificThan(Level.WARN)) {
            try {
                this.logException(logEvent);
            }
            catch (final Exception e) {
                UniverseSentryApprender.logger.warn("Failed to log event with sentry", e);
            }
        }
        else {
            try {
                this.logBreadcrumb(logEvent);
            }
            catch (final Exception e) {
                UniverseSentryApprender.logger.warn("Failed to log event with sentry", e);
            }
        }
    }
    
    private void logException(final LogEvent e) {
        final SentryEvent event = new SentryEvent(e.getThrown());
        final Message sentryMessage = new Message();
        sentryMessage.setMessage(e.getMessage().getFormattedMessage());
        event.setThrowable(e.getThrown());
        event.setLevel(this.getLevel(e.getLevel()));
        event.setLogger(e.getLoggerName());
        event.setTransaction(e.getLoggerName());
        event.setExtra("thread_name", e.getThreadName());
        final boolean hasContext = e.getContextData() != null;
        if (hasContext && e.getContextData().containsKey("pufferfishsentry_playerid")) {
            final User user = new User();
            user.setId(e.getContextData().getValue("pufferfishsentry_playerid"));
            user.setUsername(e.getContextData().getValue("pufferfishsentry_playername"));
            event.setUser(user);
        }
        if (hasContext && e.getContextData().containsKey("pufferfishsentry_pluginname")) {
            event.setExtra("plugin.name", e.getContextData().getValue("pufferfishsentry_pluginname"));
            event.setExtra("plugin.version", e.getContextData().getValue("pufferfishsentry_pluginversion"));
            event.setTransaction(e.getContextData().getValue("pufferfishsentry_pluginname"));
        }
        if (hasContext && e.getContextData().containsKey("pufferfishsentry_eventdata")) {
            final Map<String, String> eventFields = UniverseSentryApprender.GSON.fromJson(e.getContextData().getValue("pufferfishsentry_eventdata"), new TypeToken<Map<String, String>>() {}.getType());
            if (eventFields != null) {
                event.setExtra("event", eventFields);
            }
        }
        Sentry.captureEvent(event);
    }
    
    private void logBreadcrumb(final LogEvent e) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setLevel(this.getLevel(e.getLevel()));
        breadcrumb.setCategory(e.getLoggerName());
        breadcrumb.setType(e.getLoggerName());
        breadcrumb.setMessage(e.getMessage().getFormattedMessage());
        Sentry.addBreadcrumb(breadcrumb);
    }
    
    private SentryLevel getLevel(final Level level) {
        switch (level.getStandardLevel()) {
            case TRACE:
            case DEBUG: {
                return SentryLevel.DEBUG;
            }
            case WARN: {
                return SentryLevel.WARNING;
            }
            case ERROR: {
                return SentryLevel.ERROR;
            }
            case FATAL: {
                return SentryLevel.FATAL;
            }
            default: {
                return SentryLevel.INFO;
            }
        }
    }
    
    static {
        logger = LogManager.getLogger(UniverseSentryApprender.class);
        GSON = new Gson();
    }
    
    private static class SentryFilter extends AbstractFilter
    {
        @Override
        public Filter.Result filter(final org.apache.logging.log4j.core.Logger logger, final Level level, final Marker marker, final String msg, final Object... params) {
            return this.filter(logger.getName());
        }
        
        @Override
        public Filter.Result filter(final org.apache.logging.log4j.core.Logger logger, final Level level, final Marker marker, final Object msg, final Throwable t) {
            return this.filter(logger.getName());
        }
        
        @Override
        public Filter.Result filter(final LogEvent event) {
            return this.filter((event == null) ? null : event.getLoggerName());
        }
        
        private Filter.Result filter(final String loggerName) {
            return (loggerName != null && loggerName.startsWith("gg.castaway.pufferfish.sentry")) ? Filter.Result.DENY : Filter.Result.NEUTRAL;
        }
    }
}
