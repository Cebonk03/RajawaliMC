// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration.file;

import java.util.Iterator;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import java.util.LinkedHashMap;
import java.util.Map;
import org.yaml.snakeyaml.error.YAMLException;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Tag;
import org.jetbrains.annotations.NotNull;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.constructor.SafeConstructor;

public class YamlConstructor extends SafeConstructor
{
    @Deprecated(since = "1.19.4")
    public YamlConstructor() {
        this(new LoaderOptions());
    }
    
    public YamlConstructor(@NotNull final LoaderOptions loaderOptions) {
        super(loaderOptions);
        this.yamlConstructors.put(Tag.MAP, new ConstructCustomObject());
    }
    
    public void flattenMapping(@NotNull final MappingNode node) {
        super.flattenMapping(node);
    }
    
    @Nullable
    public Object construct(@NotNull final Node node) {
        return this.constructObject(node);
    }
    
    private class ConstructCustomObject extends SafeConstructor.ConstructYamlMap
    {
        private ConstructCustomObject(final YamlConstructor yamlConstructor) {
            super((SafeConstructor)yamlConstructor);
        }
        
        @Nullable
        public Object construct(@NotNull final Node node) {
            if (node.isTwoStepsConstruction()) {
                throw new YAMLException("Unexpected referential mapping structure. Node: " + String.valueOf(node));
            }
            final Map<?, ?> raw = (Map<?, ?>)super.construct(node);
            if (raw.containsKey("==")) {
                final Map<String, Object> typed = new LinkedHashMap<String, Object>(raw.size());
                for (final Map.Entry<?, ?> entry : raw.entrySet()) {
                    typed.put(entry.getKey().toString(), entry.getValue());
                }
                try {
                    return ConfigurationSerialization.deserializeObject(typed);
                }
                catch (final IllegalArgumentException ex) {
                    throw new YAMLException("Could not deserialize object", (Throwable)ex);
                }
            }
            return raw;
        }
        
        public void construct2ndStep(@NotNull final Node node, @NotNull final Object object) {
            throw new YAMLException("Unexpected referential mapping structure. Node: " + String.valueOf(node));
        }
    }
}
