// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.Property;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "ScriptAppenderSelector", category = "Core", elementType = "appender", printObject = true)
public class ScriptAppenderSelector extends AbstractAppender
{
    @PluginBuilderFactory
    public static ScriptAppenderSelector.Builder newBuilder() {
        return new ScriptAppenderSelector.Builder();
    }
    
    private ScriptAppenderSelector(final String name, final Filter filter, final Layout<? extends Serializable> layout, final Property[] properties) {
        super(name, filter, layout, true, Property.EMPTY_ARRAY);
    }
    
    @Override
    public void append(final LogEvent event) {
    }
}
