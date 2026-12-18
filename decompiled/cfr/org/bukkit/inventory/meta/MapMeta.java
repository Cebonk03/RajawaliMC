/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import org.bukkit.Color;
import org.bukkit.UndefinedNullability;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.map.MapView;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface MapMeta
extends ItemMeta {
    public boolean hasMapId();

    public int getMapId();

    @Deprecated(since="1.13.2")
    public void setMapId(int var1);

    public boolean hasMapView();

    @Nullable
    public MapView getMapView();

    public void setMapView(@UndefinedNullability(value="implementation defined") MapView var1);

    public boolean isScaling();

    public void setScaling(boolean var1);

    @Deprecated(since="1.19.4")
    public boolean hasLocationName();

    @Deprecated(since="1.19.4")
    @Nullable
    public String getLocationName();

    @Deprecated(since="1.19.4")
    public void setLocationName(@Nullable String var1);

    public boolean hasColor();

    @Nullable
    public Color getColor();

    public void setColor(@Nullable Color var1);

    @Override
    @NotNull
    public MapMeta clone();
}

