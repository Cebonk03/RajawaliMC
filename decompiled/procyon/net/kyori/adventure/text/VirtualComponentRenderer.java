// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text;

import org.jetbrains.annotations.NotNull;

public interface VirtualComponentRenderer<C>
{
    ComponentLike apply(@NotNull final C context);
    
    @NotNull
    default String fallbackString() {
        return "";
    }
}
