// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration;

import org.jetbrains.annotations.NotNull;

public class ConfigurationOptions
{
    private char pathSeparator;
    private boolean copyDefaults;
    private final Configuration configuration;
    
    protected ConfigurationOptions(@NotNull final Configuration configuration) {
        this.pathSeparator = '.';
        this.copyDefaults = false;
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
    public ConfigurationOptions pathSeparator(final char value) {
        this.pathSeparator = value;
        return this;
    }
    
    public boolean copyDefaults() {
        return this.copyDefaults;
    }
    
    @NotNull
    public ConfigurationOptions copyDefaults(final boolean value) {
        this.copyDefaults = value;
        return this;
    }
}
