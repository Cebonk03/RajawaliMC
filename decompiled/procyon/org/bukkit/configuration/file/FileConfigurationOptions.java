// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration.file;

import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationOptions;
import java.util.Arrays;
import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import java.util.Collections;
import org.jetbrains.annotations.NotNull;
import org.bukkit.configuration.MemoryConfiguration;
import java.util.List;
import org.bukkit.configuration.MemoryConfigurationOptions;

public class FileConfigurationOptions extends MemoryConfigurationOptions
{
    private List<String> header;
    private List<String> footer;
    private static final boolean PAPER_PARSE_COMMENTS_BY_DEFAULT;
    private boolean parseComments;
    
    protected FileConfigurationOptions(@NotNull final MemoryConfiguration configuration) {
        super(configuration);
        this.header = Collections.emptyList();
        this.footer = Collections.emptyList();
        this.parseComments = FileConfigurationOptions.PAPER_PARSE_COMMENTS_BY_DEFAULT;
    }
    
    @NotNull
    @Override
    public FileConfiguration configuration() {
        return (FileConfiguration)super.configuration();
    }
    
    @NotNull
    @Override
    public FileConfigurationOptions copyDefaults(final boolean value) {
        super.copyDefaults(value);
        return this;
    }
    
    @NotNull
    @Override
    public FileConfigurationOptions pathSeparator(final char value) {
        super.pathSeparator(value);
        return this;
    }
    
    @NotNull
    public List<String> getHeader() {
        return this.header;
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    public String header() {
        final StringBuilder stringHeader = new StringBuilder();
        for (final String line : this.header) {
            stringHeader.append((line == null) ? "\n" : line);
        }
        return stringHeader.toString();
    }
    
    @NotNull
    public FileConfigurationOptions setHeader(@Nullable final List<String> value) {
        this.header = ((value == null) ? Collections.emptyList() : Collections.unmodifiableList((List<? extends String>)value));
        return this;
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    public FileConfigurationOptions header(@Nullable final String value) {
        this.header = ((value == null) ? Collections.emptyList() : Collections.unmodifiableList((List<? extends String>)Arrays.asList((T[])value.split("\\n"))));
        return this;
    }
    
    @NotNull
    public List<String> getFooter() {
        return this.footer;
    }
    
    @NotNull
    public FileConfigurationOptions setFooter(@Nullable final List<String> value) {
        this.footer = ((value == null) ? Collections.emptyList() : Collections.unmodifiableList((List<? extends String>)value));
        return this;
    }
    
    public boolean parseComments() {
        return this.parseComments;
    }
    
    @NotNull
    public MemoryConfigurationOptions parseComments(final boolean value) {
        this.parseComments = value;
        return this;
    }
    
    @Deprecated(since = "1.18.1")
    public boolean copyHeader() {
        return this.parseComments;
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    public FileConfigurationOptions copyHeader(final boolean value) {
        this.parseComments = value;
        return this;
    }
    
    static {
        PAPER_PARSE_COMMENTS_BY_DEFAULT = Boolean.parseBoolean(System.getProperty("Paper.parseYamlCommentsByDefault", "true"));
    }
}
