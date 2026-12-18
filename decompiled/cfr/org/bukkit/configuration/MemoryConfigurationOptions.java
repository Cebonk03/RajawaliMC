/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.configuration;

import org.bukkit.configuration.ConfigurationOptions;
import org.bukkit.configuration.MemoryConfiguration;
import org.jetbrains.annotations.NotNull;

public class MemoryConfigurationOptions
extends ConfigurationOptions {
    private static transient /* synthetic */ String BxrokbSUjV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected MemoryConfigurationOptions(@NotNull MemoryConfiguration configuration) {
        super(configuration);
    }

    @Override
    @NotNull
    public MemoryConfiguration configuration() {
        return (MemoryConfiguration)super.configuration();
    }

    @Override
    @NotNull
    public MemoryConfigurationOptions copyDefaults(boolean value) {
        super.copyDefaults(value);
        return this;
    }

    @Override
    @NotNull
    public MemoryConfigurationOptions pathSeparator(char value) {
        super.pathSeparator(value);
        return this;
    }
}

