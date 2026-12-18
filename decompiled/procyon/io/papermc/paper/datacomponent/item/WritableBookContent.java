// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.text.Filtered;
import java.util.List;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface WritableBookContent
{
    @Contract(value = "-> new", pure = true)
    default Builder writeableBookContent() {
        return ItemComponentTypesBridge.bridge().writeableBookContent();
    }
    
    @Contract(pure = true)
    List<Filtered<String>> pages();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<WritableBookContent>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder addPage(final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addPages(final List<String> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addFilteredPage(final Filtered<String> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addFilteredPages(final List<Filtered<String>> p0);
    }
}
