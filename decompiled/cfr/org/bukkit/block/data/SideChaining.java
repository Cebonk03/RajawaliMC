/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data;

import org.bukkit.block.data.BlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface SideChaining
extends BlockData {
    public ChainPart getSideChain();

    public void setSideChain(ChainPart var1);

    public static enum ChainPart {
        UNCONNECTED,
        RIGHT,
        CENTER,
        LEFT;

    }
}

