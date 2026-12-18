// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.io.Serializable;

public class PluginContainer implements Serializable, Cloneable, InputLocationTracker
{
    private List<Plugin> plugins;
    private Map<Object, InputLocation> locations;
    private InputLocation location;
    private InputLocation pluginsLocation;
    Map<String, Plugin> pluginMap;
    
    public void addPlugin(final Plugin plugin) {
        this.getPlugins().add(plugin);
    }
    
    public PluginContainer clone() {
        try {
            final PluginContainer copy = (PluginContainer)super.clone();
            if (this.plugins != null) {
                copy.plugins = new ArrayList<Plugin>();
                for (final Plugin item : this.plugins) {
                    copy.plugins.add(item.clone());
                }
            }
            if (copy.locations != null) {
                copy.locations = new LinkedHashMap<Object, InputLocation>(copy.locations);
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    @Override
    public InputLocation getLocation(final Object key) {
        if (!(key instanceof String)) {
            return this.getOtherLocation(key);
        }
        final String s = (String)key;
        switch (s) {
            case "": {
                return this.location;
            }
            case "plugins": {
                return this.pluginsLocation;
            }
            default: {
                return this.getOtherLocation(key);
            }
        }
    }
    
    @Override
    public void setLocation(final Object key, final InputLocation location) {
        if (!(key instanceof String)) {
            this.setOtherLocation(key, location);
            return;
        }
        final String s = (String)key;
        switch (s) {
            case "": {
                this.location = location;
                return;
            }
            case "plugins": {
                this.pluginsLocation = location;
                return;
            }
            default: {
                this.setOtherLocation(key, location);
            }
        }
    }
    
    public void setOtherLocation(final Object key, final InputLocation location) {
        if (location != null) {
            if (this.locations == null) {
                this.locations = new LinkedHashMap<Object, InputLocation>();
            }
            this.locations.put(key, location);
        }
    }
    
    private InputLocation getOtherLocation(final Object key) {
        return (this.locations != null) ? this.locations.get(key) : null;
    }
    
    public List<Plugin> getPlugins() {
        if (this.plugins == null) {
            this.plugins = new ArrayList<Plugin>();
        }
        return this.plugins;
    }
    
    public void removePlugin(final Plugin plugin) {
        this.getPlugins().remove(plugin);
    }
    
    public void setPlugins(final List<Plugin> plugins) {
        this.plugins = plugins;
    }
    
    public synchronized void flushPluginMap() {
        this.pluginMap = null;
    }
    
    public synchronized Map<String, Plugin> getPluginsAsMap() {
        if (this.pluginMap == null) {
            this.pluginMap = new LinkedHashMap<String, Plugin>();
            if (this.plugins != null) {
                for (final Plugin plugin : this.plugins) {
                    this.pluginMap.put(plugin.getKey(), plugin);
                }
            }
        }
        return this.pluginMap;
    }
    
    @Override
    public String toString() {
        return "PluginContainer {}";
    }
}
