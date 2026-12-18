/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.scoreboard;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.OfflinePlayer;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Score {
    @Deprecated(since="1.7.8")
    @NotNull
    public OfflinePlayer getPlayer();

    @NotNull
    public String getEntry();

    @NotNull
    public Objective getObjective();

    public int getScore();

    public void setScore(int var1);

    public boolean isScoreSet();

    @Nullable
    public Scoreboard getScoreboard();

    public void resetScore() throws IllegalStateException;

    public boolean isTriggerable();

    public void setTriggerable(boolean var1);

    @Nullable
    public Component customName();

    public void customName(@Nullable Component var1);

    @Nullable
    public NumberFormat numberFormat();

    public void numberFormat(@Nullable NumberFormat var1);
}

