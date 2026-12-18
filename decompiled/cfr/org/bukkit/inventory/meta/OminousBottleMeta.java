/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

public interface OminousBottleMeta
extends ItemMeta {
    public boolean hasAmplifier();

    public int getAmplifier();

    public void setAmplifier(int var1);

    @Override
    @NotNull
    public OminousBottleMeta clone();
}

