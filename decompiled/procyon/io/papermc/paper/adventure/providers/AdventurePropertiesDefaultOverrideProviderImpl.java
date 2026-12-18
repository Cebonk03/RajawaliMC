// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.internal.properties.AdventureProperties;

public class AdventurePropertiesDefaultOverrideProviderImpl implements AdventureProperties.DefaultOverrideProvider
{
    @Nullable
    @Override
    public <T> T overrideDefault(final AdventureProperties.Property<T> property, @Nullable final T existingDefault) {
        if (property == AdventureProperties.DEFAULT_FLATTENER_NESTING_LIMIT) {
            return (T)Integer.valueOf(30);
        }
        return null;
    }
}
