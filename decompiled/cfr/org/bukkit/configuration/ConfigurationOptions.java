/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.configuration;

import org.bukkit.configuration.Configuration;
import org.jetbrains.annotations.NotNull;

public class ConfigurationOptions {
    private char pathSeparator = (char)46;
    private boolean copyDefaults = false;
    private final Configuration configuration;
    private static transient /* synthetic */ String cpwdVrSNrz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected ConfigurationOptions(@NotNull Configuration configuration) {
        this.configuration = configuration;
    }

    @NotNull
    public Configuration configuration() {
        return this.configuration;
    }

    public char pathSeparator() {
        return this.pathSeparator;
    }

    @NotNull
    public ConfigurationOptions pathSeparator(char value) {
        this.pathSeparator = value;
        return this;
    }

    public boolean copyDefaults() {
        return this.copyDefaults;
    }

    @NotNull
    public ConfigurationOptions copyDefaults(boolean value) {
        this.copyDefaults = value;
        return this;
    }
}

