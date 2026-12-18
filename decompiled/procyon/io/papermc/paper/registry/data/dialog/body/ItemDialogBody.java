// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.body;

import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public non-sealed interface ItemDialogBody extends DialogBody
{
    @Contract(pure = true)
    ItemStack item();
    
    @Contract(pure = true)
    PlainMessageDialogBody description();
    
    @Contract(pure = true)
    boolean showDecorations();
    
    @Contract(pure = true)
    boolean showTooltip();
    
    @Contract(pure = true)
    int width();
    
    @Contract(pure = true)
    int height();
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder description(final PlainMessageDialogBody p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder showDecorations(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder showTooltip(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder width(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder height(final int p0);
        
        @Contract(value = "-> new", pure = true)
        ItemDialogBody build();
    }
}
