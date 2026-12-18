/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Waterlogged;

public interface DecoratedPot
extends Directional,
Waterlogged {
    public boolean isCracked();

    public void setCracked(boolean var1);
}

