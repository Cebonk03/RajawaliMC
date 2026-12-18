// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.bukkit.map.MapCursor;
import org.jetbrains.annotations.Contract;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface MapDecorations
{
    @Contract(value = "_ -> new", pure = true)
    default MapDecorations mapDecorations(final Map<String, DecorationEntry> entries) {
        return mapDecorations().putAll(entries).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder mapDecorations() {
        return ItemComponentTypesBridge.bridge().mapDecorations();
    }
    
    @Contract(value = "_, _, _, _ -> new", pure = true)
    default DecorationEntry decorationEntry(final MapCursor.Type type, final double x, final double z, final float rotation) {
        return ItemComponentTypesBridge.bridge().decorationEntry(type, x, z, rotation);
    }
    
    @Contract(pure = true)
    DecorationEntry decoration(final String p0);
    
    @Contract(pure = true)
    Map<String, DecorationEntry> decorations();
    
    @ApiStatus.NonExtendable
    @ApiStatus.Experimental
    public interface Builder extends DataComponentBuilder<MapDecorations>
    {
        @Contract(value = "_, _ -> this", mutates = "this")
        Builder put(final String p0, final DecorationEntry p1);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder putAll(final Map<String, DecorationEntry> p0);
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface DecorationEntry
    {
        @Contract(pure = true)
        MapCursor.Type type();
        
        @Contract(pure = true)
        double x();
        
        @Contract(pure = true)
        double z();
        
        @Contract(pure = true)
        float rotation();
    }
}
