/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.appender.rolling;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.rolling.AbstractTriggeringPolicy;
import org.apache.logging.log4j.core.appender.rolling.RollingFileManager;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;

@Plugin(name="NoOpTriggeringPolicy", category="Core", printObject=true)
public class NoOpTriggeringPolicy
extends AbstractTriggeringPolicy {
    public static final NoOpTriggeringPolicy INSTANCE = new NoOpTriggeringPolicy();
    private static transient /* synthetic */ String NtgSKAvOAs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @PluginFactory
    public static NoOpTriggeringPolicy createPolicy() {
        return INSTANCE;
    }

    @Override
    public void initialize(RollingFileManager manager) {
    }

    @Override
    public boolean isTriggeringEvent(LogEvent logEvent) {
        return false;
    }
}

