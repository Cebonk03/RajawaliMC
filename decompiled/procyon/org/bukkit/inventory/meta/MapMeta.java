// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Color;
import org.bukkit.UndefinedNullability;
import org.jetbrains.annotations.Nullable;
import org.bukkit.map.MapView;

public interface MapMeta extends ItemMeta
{
    boolean hasMapId();
    
    int getMapId();
    
    @Deprecated(since = "1.13.2")
    void setMapId(final int p0);
    
    boolean hasMapView();
    
    @Nullable
    MapView getMapView();
    
    void setMapView(@UndefinedNullability("implementation defined") final MapView p0);
    
    boolean isScaling();
    
    void setScaling(final boolean p0);
    
    @Deprecated(since = "1.19.4")
    boolean hasLocationName();
    
    @Deprecated(since = "1.19.4")
    @Nullable
    String getLocationName();
    
    @Deprecated(since = "1.19.4")
    void setLocationName(@Nullable final String p0);
    
    boolean hasColor();
    
    @Nullable
    Color getColor();
    
    void setColor(@Nullable final Color p0);
    
    @NotNull
    MapMeta clone();
}
