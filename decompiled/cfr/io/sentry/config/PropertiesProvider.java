/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface PropertiesProvider {
    @Nullable
    public String getProperty(@NotNull String var1);

    @NotNull
    public Map<String, String> getMap(@NotNull String var1);

    @NotNull
    default public List<String> getList(@NotNull String property) {
        String value = this.getProperty(property);
        return value != null ? Arrays.asList(value.split(",")) : Collections.emptyList();
    }

    @NotNull
    default public String getProperty(@NotNull String property, @NotNull String defaultValue) {
        String result = this.getProperty(property);
        return result != null ? result : defaultValue;
    }

    @Nullable
    default public Boolean getBooleanProperty(@NotNull String property) {
        String result = this.getProperty(property);
        return result != null ? Boolean.valueOf(result) : null;
    }

    @Nullable
    default public Double getDoubleProperty(@NotNull String property) {
        String result = this.getProperty(property);
        return result != null ? Double.valueOf(result) : null;
    }
}

