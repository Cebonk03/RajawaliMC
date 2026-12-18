/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import io.papermc.paper.command.CommandBlockHolder;
import net.kyori.adventure.text.Component;
import org.bukkit.block.TileState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface CommandBlock
extends TileState,
CommandBlockHolder {
    @Override
    @NotNull
    public String getCommand();

    @Override
    public void setCommand(@Nullable String var1);

    @Deprecated
    @NotNull
    public String getName();

    @Deprecated
    public void setName(@Nullable String var1);

    public @NotNull Component name();

    public void name(@Nullable Component var1);
}

