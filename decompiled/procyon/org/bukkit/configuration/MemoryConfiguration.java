// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration;

import java.util.Iterator;
import java.util.Map;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MemoryConfiguration extends MemorySection implements Configuration
{
    protected Configuration defaults;
    protected MemoryConfigurationOptions options;
    
    public MemoryConfiguration() {
    }
    
    public MemoryConfiguration(@Nullable final Configuration defaults) {
        this.defaults = defaults;
    }
    
    @Override
    public void addDefault(@NotNull final String path, @Nullable final Object value) {
        Preconditions.checkArgument(path != null, (Object)"Path may not be null");
        if (this.defaults == null) {
            this.defaults = new MemoryConfiguration();
        }
        this.defaults.set(path, value);
    }
    
    @Override
    public void addDefaults(@NotNull final Map<String, Object> defaults) {
        Preconditions.checkArgument(defaults != null, (Object)"Defaults may not be null");
        for (final Map.Entry<String, Object> entry : defaults.entrySet()) {
            this.addDefault(entry.getKey(), entry.getValue());
        }
    }
    
    @Override
    public void addDefaults(@NotNull final Configuration defaults) {
        Preconditions.checkArgument(defaults != null, (Object)"Defaults may not be null");
        for (final String key : defaults.getKeys(true)) {
            if (!defaults.isConfigurationSection(key)) {
                this.addDefault(key, defaults.get(key));
            }
        }
    }
    
    @Override
    public void setDefaults(@NotNull final Configuration defaults) {
        Preconditions.checkArgument(defaults != null, (Object)"Defaults may not be null");
        this.defaults = defaults;
    }
    
    @Nullable
    @Override
    public Configuration getDefaults() {
        return this.defaults;
    }
    
    @Nullable
    @Override
    public ConfigurationSection getParent() {
        return null;
    }
    
    @NotNull
    @Override
    public MemoryConfigurationOptions options() {
        if (this.options == null) {
            this.options = new MemoryConfigurationOptions(this);
        }
        return this.options;
    }
}
