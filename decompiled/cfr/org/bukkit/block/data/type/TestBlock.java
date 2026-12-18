/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;

public interface TestBlock
extends BlockData {
    @NotNull
    public Mode getMode();

    public void setMode(@NotNull Mode var1);

    public static enum Mode {
        START,
        LOG,
        FAIL,
        ACCEPT;

    }
}

