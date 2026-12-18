/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import org.bukkit.DyeColor;
import org.bukkit.inventory.meta.BannerMeta;
import org.jetbrains.annotations.Nullable;

public interface ShieldMeta
extends BannerMeta {
    @Nullable
    public DyeColor getBaseColor();

    public void setBaseColor(@Nullable DyeColor var1);
}

