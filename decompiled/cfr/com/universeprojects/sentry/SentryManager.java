/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.sentry;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.sentry.UniverseSentryApprender;
import io.sentry.Sentry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SentryManager {
    private static final Logger LOGGER = LogManager.getLogger(SentryManager.class);
    private static boolean INITIALIZED = false;
    private static transient /* synthetic */ String RdkSCQahYX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SentryManager() {
    }

    public static synchronized void init() {
        if (INITIALIZED) {
            return;
        }
        try {
            INITIALIZED = true;
            Sentry.init(options -> {
                options.setDsn(UniverseConfig.sentryDSN);
                options.setMaxBreadcrumbs(100);
            });
            for (String tag : UniverseConfig.sentryTags) {
                String[] parts = tag.split(";");
                if (parts.length == 2) {
                    Sentry.setTag("server", parts[0]);
                    Sentry.setTag("network", parts[1]);
                    continue;
                }
                LOGGER.warn("Invalid sentry tag format: " + tag);
            }
            UniverseSentryApprender appender = new UniverseSentryApprender();
            appender.start();
            ((org.apache.logging.log4j.core.Logger)LogManager.getRootLogger()).addAppender(appender);
            LOGGER.info("Sentry logging started!");
        }
        catch (Exception e) {
            LOGGER.warn("Failed to initialize sentry!", (Throwable)e);
            INITIALIZED = false;
        }
    }
}

