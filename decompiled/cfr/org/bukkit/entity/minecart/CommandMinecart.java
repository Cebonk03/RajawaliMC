/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity.minecart;

import io.papermc.paper.command.CommandBlockHolder;
import org.bukkit.entity.Minecart;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface CommandMinecart
extends Minecart,
CommandBlockHolder {
    @Override
    @NotNull
    public String getCommand();

    @Override
    public void setCommand(@Nullable String var1);

    @Deprecated
    public void setName(@Nullable String var1);
}

