/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.configuration.type;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@DefaultQualifier(value=NonNull.class)
@ConfigSerializable
public record DependencyConfiguration(LoadOrder load, Boolean required, Boolean joinClasspath) {
    private static transient /* synthetic */ String mCZjRdSsoa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DependencyConfiguration {
        required = Objects.requireNonNullElse(required, true);
        joinClasspath = Objects.requireNonNullElse(joinClasspath, true);
    }

    @ConfigSerializable
    public static enum LoadOrder {
        BEFORE,
        AFTER,
        OMIT;

    }
}

