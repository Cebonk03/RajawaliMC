// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface DataComponentHolder extends DataComponentView
{
    @ApiStatus.Experimental
     <T> void setData(final DataComponentType.Valued<T> p0, final DataComponentBuilder<T> p1);
    
    @ApiStatus.Experimental
     <T> void setData(final DataComponentType.Valued<T> p0, final T p1);
    
    @ApiStatus.Experimental
    void setData(final DataComponentType.NonValued p0);
}
