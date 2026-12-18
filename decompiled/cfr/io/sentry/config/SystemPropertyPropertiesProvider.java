/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.config;

import io.sentry.config.AbstractPropertiesProvider;

final class SystemPropertyPropertiesProvider
extends AbstractPropertiesProvider {
    private static final String PREFIX = "sentry.";
    private static transient /* synthetic */ String LxkPZzpoHd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SystemPropertyPropertiesProvider() {
        super(PREFIX, System.getProperties());
    }
}

