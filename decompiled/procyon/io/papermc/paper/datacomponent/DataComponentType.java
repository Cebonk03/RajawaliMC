// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.Keyed;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DataComponentType extends Keyed
{
    boolean isPersistent();
    
    @ApiStatus.NonExtendable
    public interface NonValued extends DataComponentType
    {
    }
    
    @ApiStatus.NonExtendable
    public interface Valued<T> extends DataComponentType
    {
    }
}
