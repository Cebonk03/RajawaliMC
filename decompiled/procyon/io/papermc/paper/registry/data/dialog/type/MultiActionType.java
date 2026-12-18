// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.type;

import org.jetbrains.annotations.Contract;
import io.papermc.paper.registry.data.dialog.ActionButton;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public non-sealed interface MultiActionType extends DialogType
{
    @Contract(pure = true)
    List<ActionButton> actions();
    
    @Contract(pure = true)
    ActionButton exitAction();
    
    @Contract(pure = true)
    int columns();
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder exitAction(final ActionButton p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder columns(final int p0);
        
        @Contract(value = "-> new", pure = true)
        MultiActionType build();
    }
}
