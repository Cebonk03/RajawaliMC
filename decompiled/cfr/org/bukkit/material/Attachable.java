/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.material.Directional;
import org.jetbrains.annotations.NotNull;

public interface Attachable
extends Directional {
    @NotNull
    public BlockFace getAttachedFace();
}

