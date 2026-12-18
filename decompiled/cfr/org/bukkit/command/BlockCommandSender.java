/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.command;

import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public interface BlockCommandSender
extends CommandSender {
    @NotNull
    public Block getBlock();
}

