// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity.minecart;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.command.CommandBlockHolder;
import org.bukkit.entity.Minecart;

public interface CommandMinecart extends Minecart, CommandBlockHolder
{
    @NotNull
    String getCommand();
    
    void setCommand(@Nullable final String p0);
    
    @Deprecated
    void setName(@Nullable final String p0);
}
