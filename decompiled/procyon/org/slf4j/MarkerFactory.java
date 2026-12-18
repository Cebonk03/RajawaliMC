// 
// Decompiled by Procyon v0.6.0
// 

package org.slf4j;

import org.slf4j.spi.SLF4JServiceProvider;
import org.slf4j.helpers.BasicMarkerFactory;
import org.slf4j.helpers.Reporter;

public class MarkerFactory
{
    static IMarkerFactory MARKER_FACTORY;
    
    private MarkerFactory() {
    }
    
    public static Marker getMarker(final String name) {
        return MarkerFactory.MARKER_FACTORY.getMarker(name);
    }
    
    public static Marker getDetachedMarker(final String name) {
        return MarkerFactory.MARKER_FACTORY.getDetachedMarker(name);
    }
    
    public static IMarkerFactory getIMarkerFactory() {
        return MarkerFactory.MARKER_FACTORY;
    }
    
    static {
        final SLF4JServiceProvider provider = LoggerFactory.getProvider();
        if (provider != null) {
            MarkerFactory.MARKER_FACTORY = provider.getMarkerFactory();
        }
        else {
            Reporter.error("Failed to find provider");
            Reporter.error("Defaulting to BasicMarkerFactory.");
            MarkerFactory.MARKER_FACTORY = new BasicMarkerFactory();
        }
    }
}
