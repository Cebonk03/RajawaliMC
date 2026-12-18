/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.scoreboard;

import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Scoreboard {
    @Deprecated(since="1.13")
    @NotNull
    default public Objective registerNewObjective(@NotNull String name, @NotNull String criteria) {
        return this.registerNewObjective(name, criteria, name);
    }

    @Deprecated
    @NotNull
    default public Objective registerNewObjective(@NotNull String name, @NotNull String criteria, @Nullable Component displayName) {
        return this.registerNewObjective(name, criteria, displayName, RenderType.INTEGER);
    }

    @Deprecated
    @NotNull
    public Objective registerNewObjective(@NotNull String var1, @NotNull String var2, @Nullable Component var3, @NotNull RenderType var4) throws IllegalArgumentException;

    @NotNull
    default public Objective registerNewObjective(@NotNull String name, @NotNull Criteria criteria, @Nullable Component displayName) throws IllegalArgumentException {
        return this.registerNewObjective(name, criteria, displayName, RenderType.INTEGER);
    }

    @NotNull
    public Objective registerNewObjective(@NotNull String var1, @NotNull Criteria var2, @Nullable Component var3, @NotNull RenderType var4) throws IllegalArgumentException;

    @Deprecated(since="1.20.5")
    @NotNull
    default public Objective registerNewObjective(@NotNull String name, @NotNull String criteria, @NotNull String displayName) {
        return this.registerNewObjective(name, criteria, displayName, RenderType.INTEGER);
    }

    @Deprecated(since="1.20.5")
    @NotNull
    public Objective registerNewObjective(@NotNull String var1, @NotNull String var2, @NotNull String var3, @NotNull RenderType var4);

    @Deprecated
    @NotNull
    default public Objective registerNewObjective(@NotNull String name, @NotNull Criteria criteria, @NotNull String displayName) {
        return this.registerNewObjective(name, criteria, displayName, RenderType.INTEGER);
    }

    @Deprecated
    @NotNull
    default public Objective registerNewObjective(@NotNull String name, @NotNull Criteria criteria, @NotNull String displayName, @NotNull RenderType renderType) {
        return this.registerNewObjective(name, criteria, (Component)LegacyComponentSerializer.legacySection().deserialize(displayName), renderType);
    }

    @Nullable
    public Objective getObjective(@NotNull String var1);

    @Deprecated(since="1.19.2")
    @NotNull
    public Set<Objective> getObjectivesByCriteria(@NotNull String var1);

    @NotNull
    public Set<Objective> getObjectivesByCriteria(@NotNull Criteria var1);

    @NotNull
    public Set<Objective> getObjectives();

    @Nullable
    public Objective getObjective(@NotNull DisplaySlot var1);

    @NotNull
    public Set<Score> getScores(@NotNull OfflinePlayer var1);

    @NotNull
    public Set<Score> getScores(@NotNull String var1);

    public void resetScores(@NotNull OfflinePlayer var1);

    public void resetScores(@NotNull String var1);

    @Nullable
    public Team getPlayerTeam(@NotNull OfflinePlayer var1);

    @Nullable
    public Team getEntryTeam(@NotNull String var1);

    @Nullable
    public Team getTeam(@NotNull String var1);

    @NotNull
    public Set<Team> getTeams();

    @NotNull
    public Team registerNewTeam(@NotNull String var1);

    @Deprecated(since="1.7.8")
    @NotNull
    public Set<OfflinePlayer> getPlayers();

    @NotNull
    public Set<String> getEntries();

    public void clearSlot(@NotNull DisplaySlot var1);

    @NotNull
    public Set<Score> getScoresFor(@NotNull Entity var1) throws IllegalArgumentException;

    public void resetScoresFor(@NotNull Entity var1) throws IllegalArgumentException;

    @Nullable
    public Team getEntityTeam(@NotNull Entity var1) throws IllegalArgumentException;
}

