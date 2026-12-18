// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration.file;

import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationOptions;
import org.bukkit.configuration.MemoryConfigurationOptions;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import org.bukkit.configuration.MemoryConfiguration;
import org.jetbrains.annotations.NotNull;

public class YamlConfigurationOptions extends FileConfigurationOptions
{
    private int indent;
    private int width;
    private int codePointLimit;
    
    protected YamlConfigurationOptions(@NotNull final YamlConfiguration configuration) {
        super(configuration);
        this.indent = 2;
        this.width = 80;
        this.codePointLimit = Integer.MAX_VALUE;
    }
    
    @NotNull
    @Override
    public YamlConfiguration configuration() {
        return (YamlConfiguration)super.configuration();
    }
    
    @NotNull
    @Override
    public YamlConfigurationOptions copyDefaults(final boolean value) {
        super.copyDefaults(value);
        return this;
    }
    
    @NotNull
    @Override
    public YamlConfigurationOptions pathSeparator(final char value) {
        super.pathSeparator(value);
        return this;
    }
    
    @NotNull
    @Override
    public YamlConfigurationOptions setHeader(@Nullable final List<String> value) {
        super.setHeader(value);
        return this;
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    @Override
    public YamlConfigurationOptions header(@Nullable final String value) {
        super.header(value);
        return this;
    }
    
    @NotNull
    @Override
    public YamlConfigurationOptions setFooter(@Nullable final List<String> value) {
        super.setFooter(value);
        return this;
    }
    
    @NotNull
    @Override
    public YamlConfigurationOptions parseComments(final boolean value) {
        super.parseComments(value);
        return this;
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    @Override
    public YamlConfigurationOptions copyHeader(final boolean value) {
        super.copyHeader(value);
        return this;
    }
    
    public int indent() {
        return this.indent;
    }
    
    @NotNull
    public YamlConfigurationOptions indent(final int value) {
        Preconditions.checkArgument(value >= 2, (Object)"Indent must be at least 2 characters");
        Preconditions.checkArgument(value <= 9, (Object)"Indent cannot be greater than 9 characters");
        this.indent = value;
        return this;
    }
    
    public int width() {
        return this.width;
    }
    
    @NotNull
    public YamlConfigurationOptions width(final int value) {
        this.width = value;
        return this;
    }
    
    public int codePointLimit() {
        return this.codePointLimit;
    }
    
    @NotNull
    public YamlConfigurationOptions codePointLimit(final int codePointLimit) {
        this.codePointLimit = codePointLimit;
        return this;
    }
}
