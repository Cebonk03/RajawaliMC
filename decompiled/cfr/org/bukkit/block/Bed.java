/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import org.bukkit.DyeColor;
import org.bukkit.UndefinedNullability;
import org.bukkit.block.TileState;
import org.bukkit.material.Colorable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public interface Bed
extends TileState,
Colorable {
    @Override
    @NotNull
    public DyeColor getColor();

    @Override
    @Deprecated(forRemoval=true)
    @Contract(value="_ -> fail")
    public void setColor(@UndefinedNullability(value="not supported") DyeColor var1);
}

