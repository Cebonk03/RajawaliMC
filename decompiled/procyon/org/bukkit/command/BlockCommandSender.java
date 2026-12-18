// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;

public interface BlockCommandSender extends CommandSender
{
    @NotNull
    Block getBlock();
}
