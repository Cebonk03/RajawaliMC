// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.LinkedHashMap;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import java.util.Map;
import java.io.Serializable;

public class ConfigurationContainer implements Serializable, Cloneable, InputLocationTracker
{
    private String inherited;
    private Object configuration;
    private Map<Object, InputLocation> locations;
    private InputLocation location;
    private InputLocation inheritedLocation;
    private InputLocation configurationLocation;
    private boolean inheritanceApplied;
    
    public ConfigurationContainer() {
        this.inheritanceApplied = true;
    }
    
    public ConfigurationContainer clone() {
        try {
            final ConfigurationContainer copy = (ConfigurationContainer)super.clone();
            if (this.configuration != null) {
                copy.configuration = new Xpp3Dom((Xpp3Dom)this.configuration);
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
    
    public Object getConfiguration() {
        return this.configuration;
    }
    
    public String getInherited() {
        return this.inherited;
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
            case "inherited": {
                return this.inheritedLocation;
            }
            case "configuration": {
                return this.configurationLocation;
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
            case "inherited": {
                this.inheritedLocation = location;
                return;
            }
            case "configuration": {
                this.configurationLocation = location;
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
    
    public void setConfiguration(final Object configuration) {
        this.configuration = configuration;
    }
    
    public void setInherited(final String inherited) {
        this.inherited = inherited;
    }
    
    public boolean isInherited() {
        return this.inherited == null || Boolean.parseBoolean(this.inherited);
    }
    
    public void setInherited(final boolean inherited) {
        this.inherited = String.valueOf(inherited);
    }
    
    public void unsetInheritanceApplied() {
        this.inheritanceApplied = false;
    }
    
    public boolean isInheritanceApplied() {
        return this.inheritanceApplied;
    }
}
