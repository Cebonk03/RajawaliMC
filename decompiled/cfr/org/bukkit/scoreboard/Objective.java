/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.scoreboard;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Objective {
    @NotNull
    public String getName();

    public @NotNull Component displayName();

    public void displayName(@Nullable Component var1);

    @Deprecated
    @NotNull
    public String getDisplayName();

    @Deprecated
    public void setDisplayName(@NotNull String var1);

    @Deprecated(since="1.19.2")
    @NotNull
    public String getCriteria();

    @NotNull
    public Criteria getTrackedCriteria();

    public boolean isModifiable();

    @Nullable
    public Scoreboard getScoreboard();

    public void unregister();

    public void setDisplaySlot(@Nullable DisplaySlot var1);

    @Nullable
    public DisplaySlot getDisplaySlot();

    public void setRenderType(@NotNull RenderType var1);

    @NotNull
    public RenderType getRenderType();

    @NotNull
    public Score getScore(@NotNull OfflinePlayer var1);

    @NotNull
    public Score getScore(@NotNull String var1);

    @NotNull
    public Score getScoreFor(@NotNull Entity var1) throws IllegalArgumentException, IllegalStateException;

    public boolean willAutoUpdateDisplay();

    public void setAutoUpdateDisplay(boolean var1);

    @Nullable
    public NumberFormat numberFormat();

    public void numberFormat(@Nullable NumberFormat var1);
}

