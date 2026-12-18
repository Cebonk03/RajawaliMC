// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.map;

import java.awt.Image;
import org.jetbrains.annotations.Nullable;
import java.awt.Color;
import org.jetbrains.annotations.NotNull;

public interface MapCanvas
{
    @NotNull
    MapView getMapView();
    
    @NotNull
    MapCursorCollection getCursors();
    
    void setCursors(@NotNull final MapCursorCollection p0);
    
    void setPixelColor(final int p0, final int p1, @Nullable final Color p2);
    
    @Nullable
    Color getPixelColor(final int p0, final int p1);
    
    @NotNull
    Color getBasePixelColor(final int p0, final int p1);
    
    @Deprecated(since = "1.20.5")
    void setPixel(final int p0, final int p1, final byte p2);
    
    @Deprecated(since = "1.19", forRemoval = true)
    byte getPixel(final int p0, final int p1);
    
    @Deprecated(since = "1.19", forRemoval = true)
    byte getBasePixel(final int p0, final int p1);
    
    void drawImage(final int p0, final int p1, @NotNull final Image p2);
    
    void drawText(final int p0, final int p1, @NotNull final MapFont p2, @NotNull final String p3);
}
