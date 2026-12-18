// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import net.kyori.adventure.text.ComponentLike;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.text.Filtered;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface WrittenBookContent
{
    @Contract(value = "_, _ -> new", pure = true)
    default Builder writtenBookContent(final String title, final String author) {
        return writtenBookContent(Filtered.of(title, null), author);
    }
    
    @Contract(value = "_, _ -> new", pure = true)
    default Builder writtenBookContent(final Filtered<String> title, final String author) {
        return ItemComponentTypesBridge.bridge().writtenBookContent(title, author);
    }
    
    @Contract(pure = true)
    Filtered<String> title();
    
    @Contract(pure = true)
    String author();
    
    @Contract(pure = true)
    int generation();
    
    @Contract(pure = true)
    List<Filtered<Component>> pages();
    
    @Contract(pure = true)
    boolean resolved();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<WrittenBookContent>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder title(final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder filteredTitle(final Filtered<String> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder author(final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder generation(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder resolved(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addPage(final ComponentLike p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addPages(final List<? extends ComponentLike> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addFilteredPage(final Filtered<? extends ComponentLike> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addFilteredPages(final List<Filtered<? extends ComponentLike>> p0);
    }
}
