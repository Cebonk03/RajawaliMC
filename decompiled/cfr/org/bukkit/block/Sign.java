/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import io.papermc.paper.math.Position;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.DyeColor;
import org.bukkit.block.TileState;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.material.Colorable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Sign
extends TileState,
Colorable {
    @Deprecated
    @NotNull
    public List<Component> lines();

    @Deprecated
    @NotNull
    public Component line(int var1) throws IndexOutOfBoundsException;

    @Deprecated
    public void line(int var1, @NotNull Component var2) throws IndexOutOfBoundsException;

    @Deprecated(since="1.20")
    @NotNull
    public String[] getLines();

    @Deprecated(since="1.20")
    @NotNull
    public String getLine(int var1) throws IndexOutOfBoundsException;

    @Deprecated(since="1.20")
    public void setLine(int var1, @NotNull String var2) throws IndexOutOfBoundsException;

    @Deprecated(since="1.20.1")
    public boolean isEditable();

    @Deprecated(since="1.20.1")
    public void setEditable(boolean var1);

    public boolean isWaxed();

    public void setWaxed(boolean var1);

    @Deprecated(since="1.20")
    public boolean isGlowingText();

    @Deprecated(since="1.20")
    public void setGlowingText(boolean var1);

    @Override
    @Deprecated(since="1.20")
    @NotNull
    public DyeColor getColor();

    @Override
    @Deprecated(since="1.20")
    public void setColor(@NotNull DyeColor var1);

    @NotNull
    public SignSide getSide(@NotNull Side var1);

    @NotNull
    public SignSide getTargetSide(@NotNull Player var1);

    @Nullable
    public Player getAllowedEditor();

    @Nullable
    public UUID getAllowedEditorUniqueId();

    public void setAllowedEditorUniqueId(@Nullable UUID var1);

    @NotNull
    default public Side getInteractableSideFor(@NotNull Entity entity) {
        return this.getInteractableSideFor(entity.getLocation());
    }

    @NotNull
    default public Side getInteractableSideFor(@NotNull Position position) {
        return this.getInteractableSideFor(position.x(), position.z());
    }

    @NotNull
    public Side getInteractableSideFor(double var1, double var3);
}

