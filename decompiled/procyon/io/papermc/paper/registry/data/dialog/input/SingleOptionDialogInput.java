// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.input;

import io.papermc.paper.registry.data.dialog.DialogInstancesProvider;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public non-sealed interface SingleOptionDialogInput extends DialogInput
{
    @Contract(pure = true)
    int width();
    
    @Contract(pure = true)
    List<OptionEntry> entries();
    
    @Contract(pure = true)
    Component label();
    
    @Contract(pure = true)
    boolean labelVisible();
    
    @ApiStatus.NonExtendable
    public interface OptionEntry
    {
        @Contract(pure = true, value = "_, _, _ -> new")
        default OptionEntry create(final String id, final Component display, final boolean initial) {
            return DialogInstancesProvider.instance().singleOptionEntry(id, display, initial);
        }
        
        @Contract(pure = true)
        String id();
        
        @Contract(pure = true)
        Component display();
        
        @Contract(pure = true)
        boolean initial();
    }
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder width(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder labelVisible(final boolean p0);
        
        @Contract(value = "-> new", pure = true)
        SingleOptionDialogInput build();
    }
}
