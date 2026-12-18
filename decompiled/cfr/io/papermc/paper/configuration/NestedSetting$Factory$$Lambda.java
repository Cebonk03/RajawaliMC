/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration;

import io.papermc.paper.configuration.NestedSetting;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;

final class NestedSetting$Factory$$Lambda
implements NodeResolver {
    private final Object[] arg$1;
    private static transient /* synthetic */ String lxYdQlhIuN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NestedSetting$Factory$$Lambda(Object[] objectArray) {
        this.arg$1 = objectArray;
    }

    @Override
    public ConfigurationNode resolve(ConfigurationNode configurationNode) {
        return NestedSetting.Factory.lambda$make$0(this.arg$1, configurationNode);
    }
}

