// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.io.Serializable;

public class RepositoryBase implements Serializable, Cloneable, InputLocationTracker
{
    private String id;
    private String name;
    private String url;
    private String layout;
    private Map<Object, InputLocation> locations;
    private InputLocation location;
    private InputLocation idLocation;
    private InputLocation nameLocation;
    private InputLocation urlLocation;
    private InputLocation layoutLocation;
    
    public RepositoryBase() {
        this.layout = "default";
    }
    
    public RepositoryBase clone() {
        try {
            final RepositoryBase copy = (RepositoryBase)super.clone();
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
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RepositoryBase)) {
            return false;
        }
        final RepositoryBase that = (RepositoryBase)other;
        boolean result = true;
        result = (result && ((this.getId() != null) ? this.getId().equals(that.getId()) : (that.getId() == null)));
        return result;
    }
    
    public String getId() {
        return this.id;
    }
    
    public String getLayout() {
        return this.layout;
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
            case "id": {
                return this.idLocation;
            }
            case "name": {
                return this.nameLocation;
            }
            case "url": {
                return this.urlLocation;
            }
            case "layout": {
                return this.layoutLocation;
            }
            default: {
                return this.getOtherLocation(key);
            }
        }
    }
    
    public String getName() {
        return this.name;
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
            case "id": {
                this.idLocation = location;
                return;
            }
            case "name": {
                this.nameLocation = location;
                return;
            }
            case "url": {
                this.urlLocation = location;
                return;
            }
            case "layout": {
                this.layoutLocation = location;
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
    
    public String getUrl() {
        return this.url;
    }
    
    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + ((this.id != null) ? this.id.hashCode() : 0);
        return result;
    }
    
    public void setId(final String id) {
        this.id = id;
    }
    
    public void setLayout(final String layout) {
        this.layout = layout;
    }
    
    public void setName(final String name) {
        this.name = name;
    }
    
    public void setUrl(final String url) {
        this.url = url;
    }
    
    @Override
    public String toString() {
        final StringBuilder buf = new StringBuilder(128);
        buf.append("id = '");
        buf.append(this.getId());
        buf.append("'");
        return buf.toString();
    }
}
