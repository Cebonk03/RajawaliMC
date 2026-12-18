// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.attribute;

import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.key.Key;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;

public interface AttributeInstance
{
    @NotNull
    Attribute getAttribute();
    
    double getBaseValue();
    
    void setBaseValue(final double p0);
    
    @NotNull
    Collection<AttributeModifier> getModifiers();
    
    @Nullable
    AttributeModifier getModifier(@NotNull final Key p0);
    
    void removeModifier(@NotNull final Key p0);
    
    @Deprecated(forRemoval = true, since = "1.21")
    @Nullable
    AttributeModifier getModifier(@NotNull final UUID p0);
    
    @Deprecated(forRemoval = true, since = "1.21")
    void removeModifier(@NotNull final UUID p0);
    
    void addModifier(@NotNull final AttributeModifier p0);
    
    void addTransientModifier(@NotNull final AttributeModifier p0);
    
    void removeModifier(@NotNull final AttributeModifier p0);
    
    double getValue();
    
    double getDefaultValue();
}
