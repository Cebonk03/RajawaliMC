// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.sentry;

import io.sentry.SentryOptions;
import java.util.Iterator;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.LogManager;
import io.sentry.Sentry;
import com.universeprojects.config.UniverseConfig;
import org.apache.logging.log4j.Logger;

public class SentryManager
{
    private static final Logger LOGGER;
    private static boolean INITIALIZED;
    
    private SentryManager() {
    }
    
    public static synchronized void init() {
        if (SentryManager.INITIALIZED) {
            return;
        }
        try {
            SentryManager.INITIALIZED = true;
            Sentry.init(options -> {
                options.setDsn(UniverseConfig.sentryDSN);
                options.setMaxBreadcrumbs(100);
                return;
            });
            for (String tag : UniverseConfig.sentryTags) {
                final String[] parts = tag.split(";");
                if (parts.length == 2) {
                    Sentry.setTag("server", parts[0]);
                    Sentry.setTag("network", parts[1]);
                }
                else {
                    SentryManager.LOGGER.warn("Invalid sentry tag format: " + tag);
                }
            }
            final UniverseSentryApprender appender = new UniverseSentryApprender();
            appender.start();
            ((org.apache.logging.log4j.core.Logger)LogManager.getRootLogger()).addAppender(appender);
            SentryManager.LOGGER.info("Sentry logging started!");
        }
        catch (final Exception e) {
            SentryManager.LOGGER.warn("Failed to initialize sentry!", e);
            SentryManager.INITIALIZED = false;
        }
    }
    
    static {
        LOGGER = LogManager.getLogger(SentryManager.class);
        SentryManager.INITIALIZED = false;
    }
}
