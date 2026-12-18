// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender.routing;

import org.apache.logging.log4j.status.StatusLogger;
import javax.script.Bindings;
import org.apache.logging.log4j.core.script.ScriptManager;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.script.AbstractScript;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "Routes", category = "Core", printObject = true)
public final class Routes
{
    private static final String LOG_EVENT_KEY = "logEvent";
    private static final Logger LOGGER;
    private final Configuration configuration;
    private final String pattern;
    private final AbstractScript patternScript;
    private final Route[] routes;
    
    @Deprecated
    public static Routes createRoutes(final String pattern, final Route... routes) {
        if (routes == null || routes.length == 0) {
            Routes.LOGGER.error("No routes configured");
            return null;
        }
        return new Routes(null, null, pattern, routes);
    }
    
    @PluginBuilderFactory
    public static Routes.Builder newBuilder() {
        return new Routes.Builder();
    }
    
    private Routes(final Configuration configuration, final AbstractScript patternScript, final String pattern, final Route... routes) {
        this.configuration = configuration;
        this.patternScript = patternScript;
        this.pattern = pattern;
        this.routes = routes;
    }
    
    public String getPattern(final LogEvent event, final ConcurrentMap<Object, Object> scriptStaticVariables) {
        if (this.patternScript != null) {
            final ScriptManager scriptManager = this.configuration.getScriptManager();
            final Bindings bindings = scriptManager.createBindings(this.patternScript);
            bindings.put("staticVariables", (Object)scriptStaticVariables);
            bindings.put("logEvent", (Object)event);
            final Object object = scriptManager.execute(this.patternScript.getName(), bindings);
            bindings.remove("logEvent");
            return Objects.toString(object, null);
        }
        return this.pattern;
    }
    
    public AbstractScript getPatternScript() {
        return this.patternScript;
    }
    
    public Route getRoute(final String key) {
        for (final Route route : this.routes) {
            if (Objects.equals(route.getKey(), key)) {
                return route;
            }
        }
        return null;
    }
    
    public Route[] getRoutes() {
        return this.routes;
    }
    
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (final Route route : this.routes) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append(route.toString());
        }
        sb.append('}');
        return sb.toString();
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
