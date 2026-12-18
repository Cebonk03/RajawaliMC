/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta.components;

import java.util.List;
import org.bukkit.Color;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Experimental
public interface CustomModelDataComponent
extends ConfigurationSerializable {
    @NotNull
    public List<Float> getFloats();

    public void setFloats(@NotNull List<Float> var1);

    @NotNull
    public List<Boolean> getFlags();

    public void setFlags(@NotNull List<Boolean> var1);

    @NotNull
    public List<String> getStrings();

    public void setStrings(@NotNull List<String> var1);

    @NotNull
    public List<Color> getColors();

    public void setColors(@NotNull List<Color> var1);
}

