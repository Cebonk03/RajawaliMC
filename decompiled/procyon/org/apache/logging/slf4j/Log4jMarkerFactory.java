// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.slf4j;

import org.apache.logging.log4j.status.StatusLogger;
import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import org.apache.logging.log4j.MarkerManager;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Marker;
import java.util.concurrent.ConcurrentMap;
import org.apache.logging.log4j.Logger;
import org.slf4j.IMarkerFactory;

public class Log4jMarkerFactory implements IMarkerFactory
{
    private static final Logger LOGGER;
    private final ConcurrentMap<String, Marker> markerMap;
    
    public Log4jMarkerFactory() {
        this.markerMap = new ConcurrentHashMap<String, Marker>();
    }
    
    @Override
    public Marker getMarker(final String name) {
        if (name == null) {
            throw new IllegalArgumentException("Marker name must not be null");
        }
        final Marker marker = this.markerMap.get(name);
        if (marker != null) {
            return marker;
        }
        final org.apache.logging.log4j.Marker log4jMarker = MarkerManager.getMarker(name);
        return this.addMarkerIfAbsent(name, log4jMarker);
    }
    
    private Marker addMarkerIfAbsent(final String name, final org.apache.logging.log4j.Marker log4jMarker) {
        final Marker marker = new Log4jMarker(this, log4jMarker);
        final Marker existing = this.markerMap.putIfAbsent(name, marker);
        return (existing == null) ? marker : existing;
    }
    
    public Marker getMarker(final Marker marker) {
        if (marker == null) {
            throw new IllegalArgumentException("Marker must not be null");
        }
        final Marker m = this.markerMap.get(marker.getName());
        if (m != null) {
            return m;
        }
        return this.addMarkerIfAbsent(marker.getName(), convertMarker(marker));
    }
    
    org.apache.logging.log4j.Marker getLog4jMarker(final Marker marker) {
        if (marker == null) {
            return null;
        }
        if (marker instanceof Log4jMarker) {
            return ((Log4jMarker)marker).getLog4jMarker();
        }
        return ((Log4jMarker)this.getMarker(marker)).getLog4jMarker();
    }
    
    static org.apache.logging.log4j.Marker convertMarker(final Marker original) {
        if (original == null) {
            throw new IllegalArgumentException("Marker must not be null");
        }
        return convertMarker(original, new ArrayList<Marker>());
    }
    
    private static org.apache.logging.log4j.Marker convertMarker(final Marker original, final Collection<Marker> visited) {
        final org.apache.logging.log4j.Marker marker = MarkerManager.getMarker(original.getName());
        if (original.hasReferences()) {
            for (final Marker next : original) {
                if (visited.contains(next)) {
                    Log4jMarkerFactory.LOGGER.warn("Found a cycle in Marker [{}]. Cycle will be broken.", next.getName());
                }
                else {
                    visited.add(next);
                    marker.addParents(convertMarker(next, visited));
                }
            }
        }
        return marker;
    }
    
    @Override
    public boolean exists(final String name) {
        return this.markerMap.containsKey(name);
    }
    
    @Override
    public boolean detachMarker(final String name) {
        return false;
    }
    
    @Override
    public Marker getDetachedMarker(final String name) {
        Log4jMarkerFactory.LOGGER.warn("Log4j does not support detached Markers. Returned Marker [{}] will be unchanged.", name);
        return this.getMarker(name);
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
