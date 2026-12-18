/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data;

import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;

public interface FaceAttachable
extends BlockData {
    @NotNull
    public AttachedFace getAttachedFace();

    public void setAttachedFace(@NotNull AttachedFace var1);

    public static enum AttachedFace {
        FLOOR,
        WALL,
        CEILING;

    }
}

