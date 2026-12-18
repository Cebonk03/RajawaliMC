// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender.db;

import org.apache.logging.log4j.status.StatusLogger;
import java.util.Objects;
import org.apache.logging.log4j.util.Strings;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.StringLayout;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "ColumnMapping", category = "Core", printObject = true)
public class ColumnMapping
{
    public static final ColumnMapping[] EMPTY_ARRAY;
    private static final Logger LOGGER;
    private final StringLayout layout;
    private final String literalValue;
    private final String name;
    private final String nameKey;
    private final String parameter;
    private final String source;
    private final Class<?> type;
    
    @PluginBuilderFactory
    public static ColumnMapping.Builder newBuilder() {
        return new ColumnMapping.Builder();
    }
    
    public static String toKey(final String name) {
        return Strings.toRootUpperCase(name);
    }
    
    private ColumnMapping(final String name, final String source, final StringLayout layout, final String literalValue, final String parameter, final Class<?> type) {
        this.name = Objects.requireNonNull(name);
        this.nameKey = toKey(name);
        this.source = source;
        this.layout = layout;
        this.literalValue = literalValue;
        this.parameter = parameter;
        this.type = type;
    }
    
    public StringLayout getLayout() {
        return this.layout;
    }
    
    public String getLiteralValue() {
        return this.literalValue;
    }
    
    public String getName() {
        return this.name;
    }
    
    public String getNameKey() {
        return this.nameKey;
    }
    
    public String getParameter() {
        return this.parameter;
    }
    
    public String getSource() {
        return this.source;
    }
    
    public Class<?> getType() {
        return this.type;
    }
    
    @Override
    public String toString() {
        return "ColumnMapping [name=" + this.name + ", source=" + this.source + ", literalValue=" + this.literalValue + ", parameter=" + this.parameter + ", type=" + this.type + ", layout=" + this.layout + "]";
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final ColumnMapping that = (ColumnMapping)o;
        return Objects.equals(this.layout, that.layout) && Objects.equals(this.literalValue, that.literalValue) && this.name.equals(that.name) && Objects.equals(this.parameter, that.parameter) && Objects.equals(this.source, that.source) && Objects.equals(this.type, that.type);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.layout, this.literalValue, this.name, this.parameter, this.source, this.type);
    }
    
    static {
        EMPTY_ARRAY = new ColumnMapping[0];
        LOGGER = StatusLogger.getLogger();
    }
}
