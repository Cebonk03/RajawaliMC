// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.scoreboard;

import org.bukkit.entity.Entity;
import org.bukkit.OfflinePlayer;
import java.util.Set;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public interface Scoreboard
{
    @Deprecated(since = "1.13")
    @NotNull
    default Objective registerNewObjective(@NotNull final String name, @NotNull final String criteria) {
        return this.registerNewObjective(name, criteria, name);
    }
    
    @Deprecated
    @NotNull
    default Objective registerNewObjective(@NotNull final String name, @NotNull final String criteria, final Component displayName) {
        return this.registerNewObjective(name, criteria, displayName, RenderType.INTEGER);
    }
    
    @Deprecated
    @NotNull
    Objective registerNewObjective(@NotNull final String p0, @NotNull final String p1, final Component p2, @NotNull final RenderType p3) throws IllegalArgumentException;
    
    @NotNull
    default Objective registerNewObjective(@NotNull final String name, @NotNull final Criteria criteria, final Component displayName) throws IllegalArgumentException {
        return this.registerNewObjective(name, criteria, displayName, RenderType.INTEGER);
    }
    
    @NotNull
    Objective registerNewObjective(@NotNull final String p0, @NotNull final Criteria p1, final Component p2, @NotNull final RenderType p3) throws IllegalArgumentException;
    
    @Deprecated(since = "1.20.5")
    @NotNull
    default Objective registerNewObjective(@NotNull final String name, @NotNull final String criteria, @NotNull final String displayName) {
        return this.registerNewObjective(name, criteria, displayName, RenderType.INTEGER);
    }
    
    @Deprecated(since = "1.20.5")
    @NotNull
    Objective registerNewObjective(@NotNull final String p0, @NotNull final String p1, @NotNull final String p2, @NotNull final RenderType p3);
    
    @Deprecated
    @NotNull
    default Objective registerNewObjective(@NotNull final String name, @NotNull final Criteria criteria, @NotNull final String displayName) {
        return this.registerNewObjective(name, criteria, displayName, RenderType.INTEGER);
    }
    
    @Deprecated
    @NotNull
    default Objective registerNewObjective(@NotNull final String name, @NotNull final Criteria criteria, @NotNull final String displayName, @NotNull final RenderType renderType) {
        return this.registerNewObjective(name, criteria, LegacyComponentSerializer.legacySection().deserialize(displayName), renderType);
    }
    
    @Nullable
    Objective getObjective(@NotNull final String p0);
    
    @Deprecated(since = "1.19.2")
    @NotNull
    Set<Objective> getObjectivesByCriteria(@NotNull final String p0);
    
    @NotNull
    Set<Objective> getObjectivesByCriteria(@NotNull final Criteria p0);
    
    @NotNull
    Set<Objective> getObjectives();
    
    @Nullable
    Objective getObjective(@NotNull final DisplaySlot p0);
    
    @NotNull
    Set<Score> getScores(@NotNull final OfflinePlayer p0);
    
    @NotNull
    Set<Score> getScores(@NotNull final String p0);
    
    void resetScores(@NotNull final OfflinePlayer p0);
    
    void resetScores(@NotNull final String p0);
    
    @Nullable
    Team getPlayerTeam(@NotNull final OfflinePlayer p0);
    
    @Nullable
    Team getEntryTeam(@NotNull final String p0);
    
    @Nullable
    Team getTeam(@NotNull final String p0);
    
    @NotNull
    Set<Team> getTeams();
    
    @NotNull
    Team registerNewTeam(@NotNull final String p0);
    
    @Deprecated(since = "1.7.8")
    @NotNull
    Set<OfflinePlayer> getPlayers();
    
    @NotNull
    Set<String> getEntries();
    
    void clearSlot(@NotNull final DisplaySlot p0);
    
    @NotNull
    Set<Score> getScoresFor(@NotNull final Entity p0) throws IllegalArgumentException;
    
    void resetScoresFor(@NotNull final Entity p0) throws IllegalArgumentException;
    
    @Nullable
    Team getEntityTeam(@NotNull final Entity p0) throws IllegalArgumentException;
}
