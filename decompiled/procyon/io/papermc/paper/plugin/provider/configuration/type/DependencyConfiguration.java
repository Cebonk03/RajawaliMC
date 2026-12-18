// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration.type;

import java.util.Objects;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
@ConfigSerializable
record DependencyConfiguration(LoadOrder load, Boolean required, Boolean joinClasspath) {
    public DependencyConfiguration {
        required = Objects.requireNonNullElse(required, true);
        joinClasspath = Objects.requireNonNullElse(joinClasspath, true);
    }
    
    @ConfigSerializable
    public enum LoadOrder
    {
        BEFORE, 
        AFTER, 
        OMIT;
    }
}
