// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config;

import java.util.Objects;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import java.net.URI;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "MonitorResource", category = "Core", printObject = true)
public final class MonitorResource
{
    private final URI uri;
    
    @PluginBuilderFactory
    public static MonitorResource.Builder newBuilder() {
        return new MonitorResource.Builder();
    }
    
    private MonitorResource(final URI uri) {
        this.uri = Objects.requireNonNull(uri, "uri");
        if (!"file".equals(uri.getScheme())) {
            final String message = String.format("Only `file` scheme is supported in monitor resource URIs! Illegal URI: `%s`", uri);
            throw new IllegalArgumentException(message);
        }
    }
    
    public URI getUri() {
        return this.uri;
    }
    
    @Override
    public int hashCode() {
        return this.uri.hashCode();
    }
    
    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof MonitorResource)) {
            return false;
        }
        final MonitorResource other = (MonitorResource)object;
        return this.uri == other.uri;
    }
    
    @Override
    public String toString() {
        return String.format("MonitorResource{%s}", this.uri);
    }
}
