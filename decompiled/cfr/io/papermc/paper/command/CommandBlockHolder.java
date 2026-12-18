/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface CommandBlockHolder {
    public String getCommand();

    public void setCommand(@Nullable String var1);

    public Component lastOutput();

    public void lastOutput(@Nullable Component var1);

    public int getSuccessCount();

    public void setSuccessCount(int var1);
}

