/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import net.kyori.adventure.internal.properties.AdventureProperties;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AdventurePropertiesDefaultOverrideProviderImpl
implements AdventureProperties.DefaultOverrideProvider {
    private static transient /* synthetic */ String gQuQYomsCe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @Nullable
    public <T> T overrideDefault(@NotNull AdventureProperties.Property<T> property, @Nullable T existingDefault) {
        if (property == AdventureProperties.DEFAULT_FLATTENER_NESTING_LIMIT) {
            return (T)Integer.valueOf(30);
        }
        return null;
    }
}

