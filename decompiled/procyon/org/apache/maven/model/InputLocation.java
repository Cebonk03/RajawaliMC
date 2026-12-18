// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.Iterator;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.io.Serializable;

public final class InputLocation implements Serializable, Cloneable, InputLocationTracker
{
    private int lineNumber;
    private int columnNumber;
    private InputSource source;
    private Map<Object, InputLocation> locations;
    private InputLocation location;
    
    public InputLocation(final int lineNumber, final int columnNumber) {
        this.lineNumber = -1;
        this.columnNumber = -1;
        this.lineNumber = lineNumber;
        this.columnNumber = columnNumber;
    }
    
    public InputLocation(final int lineNumber, final int columnNumber, final InputSource source) {
        this.lineNumber = -1;
        this.columnNumber = -1;
        this.lineNumber = lineNumber;
        this.columnNumber = columnNumber;
        this.source = source;
    }
    
    public InputLocation clone() {
        try {
            final InputLocation copy = (InputLocation)super.clone();
            if (copy.locations != null) {
                copy.locations = new LinkedHashMap<Object, InputLocation>(copy.locations);
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public int getColumnNumber() {
        return this.columnNumber;
    }
    
    public int getLineNumber() {
        return this.lineNumber;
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
            default: {
                return this.getOtherLocation(key);
            }
        }
    }
    
    public Map<Object, InputLocation> getLocations() {
        return this.locations;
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
    
    public InputSource getSource() {
        return this.source;
    }
    
    public static InputLocation merge(final InputLocation target, final InputLocation source, final boolean sourceDominant) {
        if (source == null) {
            return target;
        }
        if (target == null) {
            return source;
        }
        final InputLocation result = new InputLocation(target.getLineNumber(), target.getColumnNumber(), target.getSource());
        final Map<Object, InputLocation> sourceLocations = source.getLocations();
        final Map<Object, InputLocation> targetLocations = target.getLocations();
        Map<Object, InputLocation> locations;
        if (sourceLocations == null) {
            locations = targetLocations;
        }
        else if (targetLocations == null) {
            locations = sourceLocations;
        }
        else {
            locations = new LinkedHashMap<Object, InputLocation>();
            locations.putAll(sourceDominant ? targetLocations : sourceLocations);
            locations.putAll(sourceDominant ? sourceLocations : targetLocations);
        }
        result.setLocations(locations);
        return result;
    }
    
    public static InputLocation merge(final InputLocation target, final InputLocation source, final Collection<Integer> indices) {
        if (source == null) {
            return target;
        }
        if (target == null) {
            return source;
        }
        final InputLocation result = new InputLocation(target.getLineNumber(), target.getColumnNumber(), target.getSource());
        final Map<Object, InputLocation> sourceLocations = source.getLocations();
        final Map<Object, InputLocation> targetLocations = target.getLocations();
        Map<Object, InputLocation> locations;
        if (sourceLocations == null) {
            locations = targetLocations;
        }
        else if (targetLocations == null) {
            locations = sourceLocations;
        }
        else {
            locations = new LinkedHashMap<Object, InputLocation>();
            for (final Integer index : indices) {
                InputLocation location;
                if (index < 0) {
                    location = sourceLocations.get(~index);
                }
                else {
                    location = targetLocations.get(index);
                }
                locations.put(locations.size(), location);
            }
        }
        result.setLocations(locations);
        return result;
    }
    
    public void setLocations(final Map<Object, InputLocation> locations) {
        this.locations = locations;
    }
    
    @Override
    public String toString() {
        return this.getLineNumber() + " : " + this.getColumnNumber() + ", " + this.getSource();
    }
}
