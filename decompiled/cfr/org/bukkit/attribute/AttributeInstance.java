/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.attribute;

import java.util.Collection;
import java.util.UUID;
import net.kyori.adventure.key.Key;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface AttributeInstance {
    @NotNull
    public Attribute getAttribute();

    public double getBaseValue();

    public void setBaseValue(double var1);

    @NotNull
    public Collection<AttributeModifier> getModifiers();

    @Nullable
    public AttributeModifier getModifier(@NotNull Key var1);

    public void removeModifier(@NotNull Key var1);

    @Deprecated(forRemoval=true, since="1.21")
    @Nullable
    public AttributeModifier getModifier(@NotNull UUID var1);

    @Deprecated(forRemoval=true, since="1.21")
    public void removeModifier(@NotNull UUID var1);

    public void addModifier(@NotNull AttributeModifier var1);

    public void addTransientModifier(@NotNull AttributeModifier var1);

    public void removeModifier(@NotNull AttributeModifier var1);

    public double getValue();

    public double getDefaultValue();
}

