// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config.arbiters;

import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import javax.script.Bindings;
import java.util.Map;
import javax.script.SimpleBindings;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.script.AbstractScript;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "ScriptArbiter", category = "Core", elementType = "Arbiter", deferChildren = true, printObject = true)
public class ScriptArbiter implements Arbiter
{
    private final AbstractScript script;
    private final Configuration configuration;
    
    private ScriptArbiter(final Configuration configuration, final AbstractScript script) {
        this.configuration = configuration;
        this.script = script;
    }
    
    @Override
    public boolean isCondition() {
        final SimpleBindings bindings = new SimpleBindings();
        bindings.putAll(this.configuration.getProperties());
        bindings.put("substitutor", (Object)this.configuration.getStrSubstitutor());
        final Object object = this.configuration.getScriptManager().execute(this.script.getName(), (Bindings)bindings);
        return Boolean.parseBoolean(object.toString());
    }
    
    @PluginBuilderFactory
    public static ScriptArbiter.Builder newBuilder() {
        return new ScriptArbiter.Builder();
    }
}
