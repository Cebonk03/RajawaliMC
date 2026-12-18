/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Waterlogged;
import org.jetbrains.annotations.NotNull;

public interface Chest
extends Directional,
Waterlogged {
    @NotNull
    public Type getType();

    public void setType(@NotNull Type var1);

    public static enum Type {
        SINGLE,
        LEFT,
        RIGHT;

    }
}

