// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
@ApiStatus.Experimental
public interface MapId
{
    @Contract(value = "_ -> new", pure = true)
    default MapId mapId(final int id) {
        return ItemComponentTypesBridge.bridge().mapId(id);
    }
    
    @Contract(pure = true)
    int id();
}
