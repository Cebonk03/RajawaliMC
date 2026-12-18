// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.lookup;

import java.util.HashMap;
import org.apache.logging.log4j.core.LogEvent;
import java.util.Collections;
import org.apache.logging.log4j.core.config.Property;
import java.util.Map;

public final class PropertiesLookup implements StrLookup
{
    private final Map<String, String> contextProperties;
    private final Map<String, PropertiesLookup.ConfigurationPropertyResult> configurationProperties;
    
    public PropertiesLookup(final Property[] configProperties, final Map<String, String> contextProperties) {
        this.contextProperties = ((contextProperties == null) ? Collections.emptyMap() : contextProperties);
        this.configurationProperties = ((configProperties == null) ? Collections.emptyMap() : createConfigurationPropertyMap(configProperties));
    }
    
    public PropertiesLookup(final Map<String, String> properties) {
        this(Property.EMPTY_ARRAY, properties);
    }
    
    @Override
    public String lookup(final LogEvent event, final String key) {
        return this.lookup(key);
    }
    
    @Override
    public String lookup(final String key) {
        final LookupResult result = this.evaluate(key);
        return (result == null) ? null : result.value();
    }
    
    @Override
    public LookupResult evaluate(final String key) {
        if (key == null) {
            return null;
        }
        final LookupResult configResult = (LookupResult)this.configurationProperties.get(key);
        if (configResult != null) {
            return configResult;
        }
        final String contextResult = this.contextProperties.get(key);
        return (LookupResult)((contextResult == null) ? null : new PropertiesLookup.ContextPropertyResult(contextResult));
    }
    
    @Override
    public LookupResult evaluate(final LogEvent event, final String key) {
        return this.evaluate(key);
    }
    
    @Override
    public String toString() {
        return "PropertiesLookup{contextProperties=" + this.contextProperties + ", configurationProperties=" + this.configurationProperties + '}';
    }
    
    private static Map<String, PropertiesLookup.ConfigurationPropertyResult> createConfigurationPropertyMap(final Property[] props) {
        final Map<String, PropertiesLookup.ConfigurationPropertyResult> result = new HashMap<String, PropertiesLookup.ConfigurationPropertyResult>(props.length);
        for (final Property property : props) {
            result.put(property.getName(), new PropertiesLookup.ConfigurationPropertyResult(property.getRawValue()));
        }
        return result;
    }
}
