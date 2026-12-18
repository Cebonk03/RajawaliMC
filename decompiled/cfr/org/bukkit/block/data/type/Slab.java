/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Waterlogged;
import org.jetbrains.annotations.NotNull;

public interface Slab
extends Waterlogged {
    @NotNull
    public Type getType();

    public void setType(@NotNull Type var1);

    public static enum Type {
        TOP,
        BOTTOM,
        DOUBLE;

    }
}

