/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Waterlogged;

public interface DriedGhast
extends Directional,
Waterlogged {
    public int getHydration();

    public void setHydration(int var1);

    public int getMaximumHydration();
}

