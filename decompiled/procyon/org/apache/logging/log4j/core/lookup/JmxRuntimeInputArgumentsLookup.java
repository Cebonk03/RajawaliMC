// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.lookup;

import org.apache.logging.log4j.status.StatusLogger;
import java.util.Collections;
import java.lang.management.ManagementFactory;
import org.apache.logging.log4j.core.util.internal.SystemUtils;
import org.apache.logging.log4j.core.LogEvent;
import java.util.Map;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "jvmrunargs", category = "Lookup")
public class JmxRuntimeInputArgumentsLookup extends MapLookup
{
    private static final Logger LOGGER;
    public static final JmxRuntimeInputArgumentsLookup JMX_SINGLETON;
    
    public JmxRuntimeInputArgumentsLookup() {
        this(getMapFromJmx());
    }
    
    public JmxRuntimeInputArgumentsLookup(final Map<String, String> map) {
        super(map);
    }
    
    @Override
    public String lookup(final LogEvent ignored, final String key) {
        if (key == null) {
            return null;
        }
        final Map<String, String> map = this.getMap();
        return (map == null) ? null : map.get(key);
    }
    
    private static Map<String, String> getMapFromJmx() {
        if (!SystemUtils.isOsAndroid()) {
            try {
                return MapLookup.toMap(ManagementFactory.getRuntimeMXBean().getInputArguments());
            }
            catch (final LinkageError e) {
                JmxRuntimeInputArgumentsLookup.LOGGER.warn("Failed to get JMX arguments from JVM.", e);
            }
        }
        return Collections.emptyMap();
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
        JMX_SINGLETON = new JmxRuntimeInputArgumentsLookup();
    }
}
