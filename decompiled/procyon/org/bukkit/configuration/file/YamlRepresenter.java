// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration.file;

import java.util.Map;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import java.util.LinkedHashMap;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.representer.SafeRepresenter;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.representer.Representer;

public class YamlRepresenter extends Representer
{
    @Deprecated(since = "1.19.4")
    public YamlRepresenter() {
        this(new DumperOptions());
    }
    
    public YamlRepresenter(@NotNull final DumperOptions options) {
        super(options);
        this.multiRepresenters.put(ConfigurationSection.class, new RepresentConfigurationSection());
        this.multiRepresenters.put(ConfigurationSerializable.class, new RepresentConfigurationSerializable());
        this.multiRepresenters.remove(Enum.class);
    }
    
    private class RepresentConfigurationSection extends SafeRepresenter.RepresentMap
    {
        private RepresentConfigurationSection(final YamlRepresenter yamlRepresenter) {
            super((SafeRepresenter)yamlRepresenter);
        }
        
        @NotNull
        public Node representData(@NotNull final Object data) {
            return super.representData((Object)((ConfigurationSection)data).getValues(false));
        }
    }
    
    private class RepresentConfigurationSerializable extends SafeRepresenter.RepresentMap
    {
        private RepresentConfigurationSerializable(final YamlRepresenter yamlRepresenter) {
            super((SafeRepresenter)yamlRepresenter);
        }
        
        @NotNull
        public Node representData(@NotNull final Object data) {
            final ConfigurationSerializable serializable = (ConfigurationSerializable)data;
            final Map<String, Object> values = new LinkedHashMap<String, Object>();
            values.put("==", ConfigurationSerialization.getAlias(serializable.getClass()));
            values.putAll(serializable.serialize());
            return super.representData((Object)values);
        }
    }
}
