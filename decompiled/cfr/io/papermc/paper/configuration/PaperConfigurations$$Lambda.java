/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration;

import io.papermc.paper.configuration.Configurations;
import io.papermc.paper.configuration.PaperConfigurations;
import io.papermc.paper.configuration.transformation.Transformations;
import java.util.function.Consumer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;

final class PaperConfigurations$$Lambda
implements Consumer {
    private final ConfigurationTransformation.Builder arg$1;
    private final Configurations.ContextMap arg$2;
    private final ConfigurationNode arg$3;
    private static transient /* synthetic */ String auBBSCKMSl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperConfigurations$$Lambda(ConfigurationTransformation.Builder builder, Configurations.ContextMap contextMap, ConfigurationNode configurationNode) {
        this.arg$1 = builder;
        this.arg$2 = contextMap;
        this.arg$3 = configurationNode;
    }

    public void accept(Object object) {
        PaperConfigurations.lambda$applyDefaultsAwareWorldConfigTransformations$7(this.arg$1, this.arg$2, this.arg$3, (Transformations.DefaultsAware)object);
    }
}

