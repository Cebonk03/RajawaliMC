// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface VirtualComponent extends TextComponent
{
    @NotNull
    Class<?> contextType();
    
    @NotNull
    VirtualComponentRenderer<?> renderer();
}
