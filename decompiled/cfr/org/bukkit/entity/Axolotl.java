/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.entity.Bucketable;
import org.bukkit.entity.Animals;
import org.jetbrains.annotations.NotNull;

public interface Axolotl
extends Animals,
Bucketable {
    public boolean isPlayingDead();

    public void setPlayingDead(boolean var1);

    @NotNull
    public Variant getVariant();

    public void setVariant(@NotNull Variant var1);

    public static enum Variant {
        LUCY,
        WILD,
        GOLD,
        CYAN,
        BLUE;

    }
}

