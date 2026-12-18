// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog;

import org.jetbrains.annotations.Contract;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ActionButton
{
    @Contract(value = "_, _, _, _ -> new", pure = true)
    default ActionButton create(final Component label, final Component tooltip, final int width, final DialogAction action) {
        return builder(label).tooltip(tooltip).width(width).action(action).build();
    }
    
    @Contract(pure = true, value = "_ -> new")
    default Builder builder(final Component label) {
        return DialogInstancesProvider.instance().actionButtonBuilder(label);
    }
    
    @Contract(pure = true)
    Component label();
    
    @Contract(pure = true)
    Component tooltip();
    
    @Contract(pure = true)
    int width();
    
    @Contract(pure = true)
    DialogAction action();
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder tooltip(final Component p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder width(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder action(final DialogAction p0);
        
        @Contract(value = "-> new", pure = true)
        ActionButton build();
    }
}
