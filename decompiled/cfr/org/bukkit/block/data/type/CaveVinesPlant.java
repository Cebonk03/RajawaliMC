/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;

public interface CaveVinesPlant
extends BlockData {
    @Deprecated
    default public boolean isBerries() {
        return this.hasBerries();
    }

    public boolean hasBerries();

    public void setBerries(boolean var1);
}

