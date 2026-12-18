/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.configuration.file;

import java.util.LinkedHashMap;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.jetbrains.annotations.NotNull;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.representer.Representer;
import org.yaml.snakeyaml.representer.SafeRepresenter;

public class YamlRepresenter
extends Representer {
    private static transient /* synthetic */ String rPkwKWDWEM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.19.4")
    public YamlRepresenter() {
        this(new DumperOptions());
    }

    public YamlRepresenter(@NotNull DumperOptions options) {
        super(options);
        this.multiRepresenters.put(ConfigurationSection.class, new RepresentConfigurationSection(this));
        this.multiRepresenters.put(ConfigurationSerializable.class, new RepresentConfigurationSerializable(this));
        this.multiRepresenters.remove(Enum.class);
    }

    private class RepresentConfigurationSection
    extends SafeRepresenter.RepresentMap {
        private static transient /* synthetic */ String KseeMNLWtj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private RepresentConfigurationSection(YamlRepresenter yamlRepresenter) {
            super(yamlRepresenter);
        }

        @Override
        @NotNull
        public Node representData(@NotNull Object data) {
            return super.representData(((ConfigurationSection)data).getValues(false));
        }
    }

    private class RepresentConfigurationSerializable
    extends SafeRepresenter.RepresentMap {
        private static transient /* synthetic */ String qmRMKLVHYy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private RepresentConfigurationSerializable(YamlRepresenter yamlRepresenter) {
            super(yamlRepresenter);
        }

        @Override
        @NotNull
        public Node representData(@NotNull Object data) {
            ConfigurationSerializable serializable = (ConfigurationSerializable)data;
            LinkedHashMap<String, Object> values = new LinkedHashMap<String, Object>();
            values.put("==", ConfigurationSerialization.getAlias(serializable.getClass()));
            values.putAll(serializable.serialize());
            return super.representData(values);
        }
    }
}

