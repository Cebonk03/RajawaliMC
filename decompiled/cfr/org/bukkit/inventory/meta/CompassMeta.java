/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import org.bukkit.Location;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.Nullable;

public interface CompassMeta
extends ItemMeta {
    public boolean hasLodestone();

    @Nullable
    public Location getLodestone();

    public void setLodestone(@Nullable Location var1);

    public boolean isLodestoneTracked();

    public void setLodestoneTracked(boolean var1);

    public boolean isLodestoneCompass();

    public void clearLodestone();

    @Override
    public CompassMeta clone();
}

