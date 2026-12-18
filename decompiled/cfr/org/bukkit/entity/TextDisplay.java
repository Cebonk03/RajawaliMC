/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.entity.Display;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface TextDisplay
extends Display {
    @Deprecated
    @Nullable
    public String getText();

    @Deprecated
    public void setText(@Nullable String var1);

    public @NotNull Component text();

    public void text(@Nullable Component var1);

    public int getLineWidth();

    public void setLineWidth(int var1);

    @Nullable
    public Color getBackgroundColor();

    public void setBackgroundColor(@Nullable Color var1);

    public byte getTextOpacity();

    public void setTextOpacity(byte var1);

    public boolean isShadowed();

    public void setShadowed(boolean var1);

    public boolean isSeeThrough();

    public void setSeeThrough(boolean var1);

    public boolean isDefaultBackground();

    public void setDefaultBackground(boolean var1);

    @NotNull
    public TextAlignment getAlignment();

    public void setAlignment(@NotNull TextAlignment var1);

    public static enum TextAlignment {
        CENTER,
        LEFT,
        RIGHT;

    }
}

