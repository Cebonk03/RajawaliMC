/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.sign;

import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.material.Colorable;
import org.jetbrains.annotations.NotNull;

public interface SignSide
extends Colorable {
    @NotNull
    public List<Component> lines();

    @NotNull
    public Component line(int var1) throws IndexOutOfBoundsException;

    public void line(int var1, @NotNull Component var2) throws IndexOutOfBoundsException;

    @Deprecated
    @NotNull
    public String[] getLines();

    @Deprecated
    @NotNull
    public String getLine(int var1) throws IndexOutOfBoundsException;

    @Deprecated
    public void setLine(int var1, @NotNull String var2) throws IndexOutOfBoundsException;

    public boolean isGlowingText();

    public void setGlowingText(boolean var1);
}

