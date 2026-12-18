/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.config;

import java.util.Properties;
import org.jetbrains.annotations.Nullable;

interface PropertiesLoader {
    @Nullable
    public Properties load();
}

