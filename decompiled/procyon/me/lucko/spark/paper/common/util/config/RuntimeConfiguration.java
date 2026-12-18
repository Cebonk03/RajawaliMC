// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.util.config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public enum RuntimeConfiguration implements Configuration
{
    SYSTEM_PROPERTIES {
        @Override
        public String getString(final String path, final String def) {
            return System.getProperty("spark." + path, def);
        }
    }, 
    ENVIRONMENT_VARIABLES {
        @Override
        public String getString(final String path, final String def) {
            final String name = "SPARK_" + path.replace(".", "_").replace("-", "_").toUpperCase();
            final String value = System.getenv(name);
            return (value != null) ? value : def;
        }
    };
    
    @Override
    public boolean getBoolean(final String path, final boolean def) {
        return Boolean.parseBoolean(this.getString(path, Boolean.toString(def)));
    }
    
    @Override
    public int getInteger(final String path, final int def) {
        try {
            return Integer.parseInt(this.getString(path, Integer.toString(def)));
        }
        catch (final NumberFormatException e) {
            return def;
        }
    }
    
    @Override
    public List<String> getStringList(final String path) {
        final String value = this.getString(path, "");
        if (value.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.asList(value.split(","));
    }
    
    @Override
    public boolean contains(final String path) {
        return this.getString(path, null) != null;
    }
    
    @Override
    public void load() {
    }
    
    @Override
    public void save() {
    }
    
    @Override
    public void setString(final String path, final String value) {
    }
    
    @Override
    public void setBoolean(final String path, final boolean value) {
    }
    
    @Override
    public void setInteger(final String path, final int value) {
    }
    
    @Override
    public void setStringList(final String path, final List<String> value) {
    }
    
    @Override
    public void remove(final String path) {
    }
}
