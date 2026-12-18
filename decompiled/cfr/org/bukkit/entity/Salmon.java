/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.entity.SchoolableFish;
import org.jetbrains.annotations.NotNull;

public interface Salmon
extends SchoolableFish {
    @NotNull
    public Variant getVariant();

    public void setVariant(@NotNull Variant var1);

    public static enum Variant {
        SMALL,
        MEDIUM,
        LARGE;

    }
}

