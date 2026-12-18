// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.io.Serializable;

public class PatternSet implements Serializable, Cloneable, InputLocationTracker
{
    private List<String> includes;
    private List<String> excludes;
    private Map<Object, InputLocation> locations;
    private InputLocation location;
    private InputLocation includesLocation;
    private InputLocation excludesLocation;
    
    public void addExclude(final String string) {
        this.getExcludes().add(string);
    }
    
    public void addInclude(final String string) {
        this.getIncludes().add(string);
    }
    
    public PatternSet clone() {
        try {
            final PatternSet copy = (PatternSet)super.clone();
            if (this.includes != null) {
                (copy.includes = new ArrayList<String>()).addAll(this.includes);
            }
            if (this.excludes != null) {
                (copy.excludes = new ArrayList<String>()).addAll(this.excludes);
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
    
    public List<String> getExcludes() {
        if (this.excludes == null) {
            this.excludes = new ArrayList<String>();
        }
        return this.excludes;
    }
    
    public List<String> getIncludes() {
        if (this.includes == null) {
            this.includes = new ArrayList<String>();
        }
        return this.includes;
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
            case "includes": {
                return this.includesLocation;
            }
            case "excludes": {
                return this.excludesLocation;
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
            case "includes": {
                this.includesLocation = location;
                return;
            }
            case "excludes": {
                this.excludesLocation = location;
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
    
    public void removeExclude(final String string) {
        this.getExcludes().remove(string);
    }
    
    public void removeInclude(final String string) {
        this.getIncludes().remove(string);
    }
    
    public void setExcludes(final List<String> excludes) {
        this.excludes = excludes;
    }
    
    public void setIncludes(final List<String> includes) {
        this.includes = includes;
    }
    
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder(128);
        sb.append("PatternSet [includes: {");
        for (final String str : this.getIncludes()) {
            sb.append(str).append(", ");
        }
        if (sb.substring().equals(", ")) {
            sb.delete(sb.length() - 2, sb.length());
        }
        sb.append("}, excludes: {");
        for (final String str : this.getExcludes()) {
            sb.append(str).append(", ");
        }
        if (sb.substring().equals(", ")) {
            sb.delete(sb.length() - 2, sb.length());
        }
        sb.append("}]");
        return sb.toString();
    }
}
