// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.bukkit.Location;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface LodestoneTracker
{
    @Contract(value = "_, _ -> new", pure = true)
    default LodestoneTracker lodestoneTracker(final Location location, final boolean tracked) {
        return lodestoneTracker().location(location).tracked(tracked).build();
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder lodestoneTracker() {
        return ItemComponentTypesBridge.bridge().lodestoneTracker();
    }
    
    @Contract(value = "-> new", pure = true)
    Location location();
    
    @Contract(pure = true)
    boolean tracked();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<LodestoneTracker>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder location(final Location p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder tracked(final boolean p0);
    }
}
