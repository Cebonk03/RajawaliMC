// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scoreboard;

import java.util.Set;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.Bukkit;
import net.minecraft.world.scores.PlayerTeam;
import org.bukkit.scoreboard.Team;
import net.minecraft.world.scores.ScoreHolder;
import org.bukkit.scoreboard.Score;
import org.bukkit.OfflinePlayer;
import org.bukkit.scoreboard.DisplaySlot;
import com.google.common.collect.Iterables;
import java.util.Iterator;
import com.google.common.collect.ImmutableSet;
import net.minecraft.network.chat.numbers.NumberFormat;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import com.google.common.base.Preconditions;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import net.kyori.adventure.text.Component;
import org.bukkit.scoreboard.Scoreboard;

public final class CraftScoreboard implements Scoreboard
{
    private final net.minecraft.world.scores.Scoreboard board;
    public boolean registeredGlobally;
    
    CraftScoreboard(final net.minecraft.world.scores.Scoreboard board) {
        this.registeredGlobally = false;
        this.board = board;
    }
    
    @Override
    public Objective registerNewObjective(final String name, final String criteria, final Component displayName, final RenderType renderType) {
        return this.registerNewObjective(name, CraftCriteria.getFromBukkit(criteria), displayName, renderType);
    }
    
    @Override
    public Objective registerNewObjective(final String name, final Criteria criteria, Component displayName, final RenderType renderType) throws IllegalArgumentException {
        if (displayName == null) {
            displayName = Component.empty();
        }
        Preconditions.checkArgument(name != null, (Object)"Objective name cannot be null");
        Preconditions.checkArgument(criteria != null, (Object)"Criteria cannot be null");
        Preconditions.checkArgument(renderType != null, (Object)"RenderType cannot be null");
        Preconditions.checkArgument(name.length() <= 32767, "The name '%s' is longer than the limit of 32767 characters (%s)", name, name.length());
        Preconditions.checkArgument(this.getHandle().getObjective(name) == null, "An objective of name '%s' already exists", name);
        if (((CraftCriteria)criteria).criteria != ObjectiveCriteria.DUMMY && !this.registeredGlobally) {
            MinecraftServer.getServer().server.getScoreboardManager().registerScoreboardForVanilla(this);
            this.registeredGlobally = true;
        }
        final net.minecraft.world.scores.Objective objective = this.getHandle().addObjective(name, ((CraftCriteria)criteria).criteria, PaperAdventure.asVanilla(displayName), CraftScoreboardTranslations.fromBukkitRender(renderType), true, null);
        return new CraftObjective(this, objective);
    }
    
    @Override
    public Objective registerNewObjective(final String name, final String criteria, final String displayName, final RenderType renderType) {
        return this.registerNewObjective(name, CraftCriteria.getFromBukkit(criteria), displayName, renderType);
    }
    
    @Override
    public Objective getObjective(final String name) {
        Preconditions.checkArgument(name != null, (Object)"Objective name cannot be null");
        final net.minecraft.world.scores.Objective nms = this.getHandle().getObjective(name);
        return (nms == null) ? null : new CraftObjective(this, nms);
    }
    
    @Override
    public ImmutableSet<Objective> getObjectivesByCriteria(final String criteria) {
        Preconditions.checkArgument(criteria != null, (Object)"Criteria name cannot be null");
        final ImmutableSet.Builder<Objective> result = ImmutableSet.builder();
        for (final net.minecraft.world.scores.Objective objective : this.getHandle().getObjectives()) {
            final CraftObjective craftObjective = new CraftObjective(this, objective);
            if (craftObjective.getCriteria().equals(criteria)) {
                result.add(craftObjective);
            }
        }
        return result.build();
    }
    
    @Override
    public ImmutableSet<Objective> getObjectivesByCriteria(final Criteria criteria) {
        Preconditions.checkArgument(criteria != null, (Object)"Criteria cannot be null");
        final ImmutableSet.Builder<Objective> result = ImmutableSet.builder();
        for (final net.minecraft.world.scores.Objective objective : this.getHandle().getObjectives()) {
            final CraftObjective craftObjective = new CraftObjective(this, objective);
            if (craftObjective.getTrackedCriteria().equals(criteria)) {
                result.add(craftObjective);
            }
        }
        return result.build();
    }
    
    @Override
    public ImmutableSet<Objective> getObjectives() {
        return ImmutableSet.copyOf(Iterables.transform((Iterable<net.minecraft.world.scores.Objective>)this.getHandle().getObjectives(), input -> new CraftObjective(this, input)));
    }
    
    @Override
    public Objective getObjective(final DisplaySlot slot) {
        Preconditions.checkArgument(slot != null, (Object)"Display slot cannot be null");
        final net.minecraft.world.scores.Objective objective = this.getHandle().getDisplayObjective(CraftScoreboardTranslations.fromBukkitSlot(slot));
        if (objective == null) {
            return null;
        }
        return new CraftObjective(this, objective);
    }
    
    @Override
    public ImmutableSet<Score> getScores(final OfflinePlayer player) {
        return this.getScores(getScoreHolder(player));
    }
    
    @Override
    public ImmutableSet<Score> getScores(final String entry) {
        return this.getScores(getScoreHolder(entry));
    }
    
    private ImmutableSet<Score> getScores(final ScoreHolder entry) {
        Preconditions.checkArgument(entry != null, (Object)"Entry cannot be null");
        final ImmutableSet.Builder<Score> scores = ImmutableSet.builder();
        for (final net.minecraft.world.scores.Objective objective : this.getHandle().getObjectives()) {
            scores.add(new CraftScore(new CraftObjective(this, objective), entry));
        }
        return scores.build();
    }
    
    @Override
    public void resetScores(final OfflinePlayer player) {
        this.resetScores(getScoreHolder(player));
    }
    
    @Override
    public void resetScores(final String entry) {
        this.resetScores(getScoreHolder(entry));
    }
    
    private void resetScores(final ScoreHolder entry) {
        Preconditions.checkArgument(entry != null, (Object)"Entry cannot be null");
        for (final net.minecraft.world.scores.Objective objective : this.getHandle().getObjectives()) {
            this.getHandle().resetSinglePlayerScore(entry, objective);
        }
    }
    
    @Override
    public Team getPlayerTeam(final OfflinePlayer player) {
        Preconditions.checkArgument(player != null, (Object)"OfflinePlayer cannot be null");
        final PlayerTeam team = this.getHandle().getPlayersTeam(player.getName());
        return (team == null) ? null : new CraftTeam(this, team);
    }
    
    @Override
    public Team getEntryTeam(final String entry) {
        Preconditions.checkArgument(entry != null, (Object)"Entry cannot be null");
        final PlayerTeam team = this.getHandle().getPlayersTeam(entry);
        return (team == null) ? null : new CraftTeam(this, team);
    }
    
    @Override
    public Team getTeam(final String teamName) {
        Preconditions.checkArgument(teamName != null, (Object)"Team name cannot be null");
        final PlayerTeam team = this.getHandle().getPlayerTeam(teamName);
        return (team == null) ? null : new CraftTeam(this, team);
    }
    
    @Override
    public ImmutableSet<Team> getTeams() {
        return ImmutableSet.copyOf(Iterables.transform((Iterable<PlayerTeam>)this.getHandle().getPlayerTeams(), input -> new CraftTeam(this, input)));
    }
    
    @Override
    public Team registerNewTeam(final String name) {
        Preconditions.checkArgument(name != null, (Object)"Team name cannot be null");
        Preconditions.checkArgument(name.length() <= 32767, "Team name '%s' is longer than the limit of 32767 characters (%s)", name, name.length());
        Preconditions.checkArgument(this.getHandle().getPlayerTeam(name) == null, "Team name '%s' is already in use", name);
        return new CraftTeam(this, this.getHandle().addPlayerTeam(name));
    }
    
    @Override
    public ImmutableSet<OfflinePlayer> getPlayers() {
        final ImmutableSet.Builder<OfflinePlayer> players = ImmutableSet.builder();
        for (final ScoreHolder playerName : this.getHandle().getTrackedPlayers()) {
            players.add(Bukkit.getOfflinePlayer(playerName.getScoreboardName()));
        }
        return players.build();
    }
    
    @Override
    public ImmutableSet<String> getEntries() {
        final ImmutableSet.Builder<String> entries = ImmutableSet.builder();
        for (final ScoreHolder entry : this.getHandle().getTrackedPlayers()) {
            entries.add(entry.getScoreboardName());
        }
        return entries.build();
    }
    
    @Override
    public void clearSlot(final DisplaySlot slot) {
        Preconditions.checkArgument(slot != null, (Object)"Slot cannot be null");
        this.getHandle().setDisplayObjective(CraftScoreboardTranslations.fromBukkitSlot(slot), null);
    }
    
    @Override
    public ImmutableSet<Score> getScoresFor(final Entity entity) throws IllegalArgumentException {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        return this.getScores(((CraftEntity)entity).getHandle());
    }
    
    @Override
    public void resetScoresFor(final Entity entity) throws IllegalArgumentException {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        this.resetScores(((CraftEntity)entity).getHandle());
    }
    
    @Override
    public Team getEntityTeam(final Entity entity) throws IllegalArgumentException {
        Preconditions.checkArgument(entity != null, (Object)"Entity cannot be null");
        return this.getEntryTeam(((CraftEntity)entity).getHandle().getScoreboardName());
    }
    
    public net.minecraft.world.scores.Scoreboard getHandle() {
        return this.board;
    }
    
    static ScoreHolder getScoreHolder(final String entry) {
        return () -> entry;
    }
    
    static ScoreHolder getScoreHolder(final OfflinePlayer player) {
        Preconditions.checkArgument(player != null, (Object)"OfflinePlayer cannot be null");
        if (player instanceof final CraftPlayer craft) {
            return craft.getHandle();
        }
        return getScoreHolder(player.getName());
    }
}
