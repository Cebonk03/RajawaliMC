// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.command.CommandBlockHolder;

public interface CommandBlock extends TileState, CommandBlockHolder
{
    @NotNull
    String getCommand();
    
    void setCommand(@Nullable final String p0);
    
    @Deprecated
    @NotNull
    String getName();
    
    @Deprecated
    void setName(@Nullable final String p0);
    
    Component name();
    
    void name(final Component p0);
}
