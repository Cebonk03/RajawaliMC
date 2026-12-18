// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Contract;
import org.bukkit.UndefinedNullability;
import org.jetbrains.annotations.NotNull;
import org.bukkit.DyeColor;
import org.bukkit.material.Colorable;

public interface Bed extends TileState, Colorable
{
    @NotNull
    DyeColor getColor();
    
    @Deprecated(forRemoval = true)
    @Contract("_ -> fail")
    void setColor(@UndefinedNullability("not supported") final DyeColor p0);
}
