/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.config;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.config.AbstractConfiguration;
import org.apache.logging.log4j.core.config.ConfigurationSource;
import org.apache.logging.log4j.core.config.LoggerConfig;

public class NullConfiguration
extends AbstractConfiguration {
    public static final String NULL_NAME = "Null";
    private static transient /* synthetic */ String RmRSEvQIRa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public NullConfiguration() {
        super(null, ConfigurationSource.NULL_SOURCE);
        this.setName(NULL_NAME);
        LoggerConfig root = this.getRootLogger();
        root.setLevel(Level.OFF);
    }
}

