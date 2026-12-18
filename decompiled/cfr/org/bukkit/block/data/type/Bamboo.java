/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.type.Sapling;
import org.jetbrains.annotations.NotNull;

public interface Bamboo
extends Ageable,
Sapling {
    @NotNull
    public Leaves getLeaves();

    public void setLeaves(@NotNull Leaves var1);

    public static enum Leaves {
        NONE,
        SMALL,
        LARGE;

    }
}

