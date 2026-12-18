/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;
import org.jetbrains.annotations.NotNull;

public interface Bed
extends Directional {
    @NotNull
    public Part getPart();

    public void setPart(@NotNull Part var1);

    public boolean isOccupied();

    public void setOccupied(boolean var1);

    public static enum Part {
        HEAD,
        FOOT;

    }
}

