// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.lookup;

import org.apache.logging.log4j.core.LogEvent;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Map;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "main", category = "Lookup")
public class MainMapLookup extends MapLookup
{
    static final MapLookup MAIN_SINGLETON;
    
    public MainMapLookup() {
    }
    
    public MainMapLookup(final Map<String, String> map) {
        super(map);
    }
    
    @SuppressFBWarnings(value = { "HSM_HIDING_METHOD" }, justification = "The MapLookup.setMainArguments() method hidden by this one is deprecated.")
    public static void setMainArguments(final String... args) {
        if (args == null) {
            return;
        }
        MapLookup.initMap(args, MainMapLookup.MAIN_SINGLETON.getMap());
    }
    
    @Override
    public String lookup(final LogEvent ignored, final String key) {
        return MainMapLookup.MAIN_SINGLETON.getMap().get(key);
    }
    
    @Override
    public String lookup(final String key) {
        return MainMapLookup.MAIN_SINGLETON.getMap().get(key);
    }
    
    static {
        MAIN_SINGLETON = new MapLookup(MapLookup.newMap(0));
    }
}
