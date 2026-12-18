/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;

public interface Directional {
    public void setFacingDirection(@NotNull BlockFace var1);

    @NotNull
    public BlockFace getFacing();
}

