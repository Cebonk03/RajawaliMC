package org.bukkit.craftbukkit.scoreboard;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public final class CraftScoreboard implements Scoreboard {
   private final net.minecraft.world.scores.Scoreboard board;
   public boolean registeredGlobally = false;

   CraftScoreboard(net.minecraft.world.scores.Scoreboard board) {
      this.board = board;
   }

   @Override
   public Objective registerNewObjective(String name, String criteria, Component displayName, RenderType renderType) {
      return this.registerNewObjective(name, CraftCriteria.getFromBukkit(criteria), displayName, renderType);
   }

   @Override
   public Objective registerNewObjective(String name, Criteria criteria, Component displayName, RenderType renderType) throws IllegalArgumentException {
      if (displayName == null) {
         displayName = Component.empty();
      }

      Preconditions.checkArgument(name != null, "Objective name cannot be null");
      Preconditions.checkArgument(criteria != null, "Criteria cannot be null");
      Preconditions.checkArgument(renderType != null, "RenderType cannot be null");
      Preconditions.checkArgument(name.length() <= 32767, "The name '%s' is longer than the limit of 32767 characters (%s)", name, name.length());
      Preconditions.checkArgument(this.getHandle().getObjective(name) == null, "An objective of name '%s' already exists", name);
      if (((CraftCriteria)criteria).criteria != ObjectiveCriteria.DUMMY && !this.registeredGlobally) {
         MinecraftServer.getServer().server.getScoreboardManager().registerScoreboardForVanilla(this);
         this.registeredGlobally = true;
      }

      net.minecraft.world.scores.Objective objective = this.getHandle()
         .addObjective(
            name,
            ((CraftCriteria)criteria).criteria,
            PaperAdventure.asVanilla(displayName),
            CraftScoreboardTranslations.fromBukkitRender(renderType),
            true,
            null
         );
      return new CraftObjective(this, objective);
   }

   @Override
   public Objective registerNewObjective(String name, String criteria, String displayName, RenderType renderType) {
      return this.registerNewObjective(name, CraftCriteria.getFromBukkit(criteria), displayName, renderType);
   }

   @Override
   public Objective getObjective(String name) {
      Preconditions.checkArgument(name != null, "Objective name cannot be null");
      net.minecraft.world.scores.Objective nms = this.getHandle().getObjective(name);
      return nms == null ? null : new CraftObjective(this, nms);
   }

   public ImmutableSet<Objective> getObjectivesByCriteria(String criteria) {
      Preconditions.checkArgument(criteria != null, "Criteria name cannot be null");
      ImmutableSet.Builder<Objective> result = ImmutableSet.builder();

      for (net.minecraft.world.scores.Objective objective : this.getHandle().getObjectives()) {
         CraftObjective craftObjective = new CraftObjective(this, objective);
         if (craftObjective.getCriteria().equals(criteria)) {
            result.add(craftObjective);
         }
      }

      return result.build();
   }

   public ImmutableSet<Objective> getObjectivesByCriteria(Criteria criteria) {
      Preconditions.checkArgument(criteria != null, "Criteria cannot be null");
      ImmutableSet.Builder<Objective> result = ImmutableSet.builder();

      for (net.minecraft.world.scores.Objective objective : this.getHandle().getObjectives()) {
         CraftObjective craftObjective = new CraftObjective(this, objective);
         if (craftObjective.getTrackedCriteria().equals(criteria)) {
            result.add(craftObjective);
         }
      }

      return result.build();
   }

   public ImmutableSet<Objective> getObjectives() {
      return ImmutableSet.copyOf(Iterables.transform(this.getHandle().getObjectives(), input -> new CraftObjective(this, input)));
   }

   @Override
   public Objective getObjective(DisplaySlot slot) {
      Preconditions.checkArgument(slot != null, "Display slot cannot be null");
      net.minecraft.world.scores.Objective objective = this.getHandle().getDisplayObjective(CraftScoreboardTranslations.fromBukkitSlot(slot));
      return objective == null ? null : new CraftObjective(this, objective);
   }

   public ImmutableSet<Score> getScores(OfflinePlayer player) {
      return this.getScores(getScoreHolder(player));
   }

   public ImmutableSet<Score> getScores(String entry) {
      return this.getScores(getScoreHolder(entry));
   }

   private ImmutableSet<Score> getScores(ScoreHolder entry) {
      Preconditions.checkArgument(entry != null, "Entry cannot be null");
      ImmutableSet.Builder<Score> scores = ImmutableSet.builder();

      for (net.minecraft.world.scores.Objective objective : this.getHandle().getObjectives()) {
         scores.add(new CraftScore(new CraftObjective(this, objective), entry));
      }

      return scores.build();
   }

   @Override
   public void resetScores(OfflinePlayer player) {
      this.resetScores(getScoreHolder(player));
   }

   @Override
   public void resetScores(String entry) {
      this.resetScores(getScoreHolder(entry));
   }

   private void resetScores(ScoreHolder entry) {
      Preconditions.checkArgument(entry != null, "Entry cannot be null");

      for (net.minecraft.world.scores.Objective objective : this.getHandle().getObjectives()) {
         this.getHandle().resetSinglePlayerScore(entry, objective);
      }
   }

   @Override
   public Team getPlayerTeam(OfflinePlayer player) {
      Preconditions.checkArgument(player != null, "OfflinePlayer cannot be null");
      PlayerTeam team = this.getHandle().getPlayersTeam(player.getName());
      return team == null ? null : new CraftTeam(this, team);
   }

   @Override
   public Team getEntryTeam(String entry) {
      Preconditions.checkArgument(entry != null, "Entry cannot be null");
      PlayerTeam team = this.getHandle().getPlayersTeam(entry);
      return team == null ? null : new CraftTeam(this, team);
   }

   @Override
   public Team getTeam(String teamName) {
      Preconditions.checkArgument(teamName != null, "Team name cannot be null");
      PlayerTeam team = this.getHandle().getPlayerTeam(teamName);
      return team == null ? null : new CraftTeam(this, team);
   }

   public ImmutableSet<Team> getTeams() {
      return ImmutableSet.copyOf(Iterables.transform(this.getHandle().getPlayerTeams(), input -> new CraftTeam(this, input)));
   }

   @Override
   public Team registerNewTeam(String name) {
      Preconditions.checkArgument(name != null, "Team name cannot be null");
      Preconditions.checkArgument(name.length() <= 32767, "Team name '%s' is longer than the limit of 32767 characters (%s)", name, name.length());
      Preconditions.checkArgument(this.getHandle().getPlayerTeam(name) == null, "Team name '%s' is already in use", name);
      return new CraftTeam(this, this.getHandle().addPlayerTeam(name));
   }

   public ImmutableSet<OfflinePlayer> getPlayers() {
      ImmutableSet.Builder<OfflinePlayer> players = ImmutableSet.builder();

      for (ScoreHolder playerName : this.getHandle().getTrackedPlayers()) {
         players.add(Bukkit.getOfflinePlayer(playerName.getScoreboardName()));
      }

      return players.build();
   }

   public ImmutableSet<String> getEntries() {
      ImmutableSet.Builder<String> entries = ImmutableSet.builder();

      for (ScoreHolder entry : this.getHandle().getTrackedPlayers()) {
         entries.add(entry.getScoreboardName());
      }

      return entries.build();
   }

   @Override
   public void clearSlot(DisplaySlot slot) {
      Preconditions.checkArgument(slot != null, "Slot cannot be null");
      this.getHandle().setDisplayObjective(CraftScoreboardTranslations.fromBukkitSlot(slot), null);
   }

   public ImmutableSet<Score> getScoresFor(Entity entity) throws IllegalArgumentException {
      Preconditions.checkArgument(entity != null, "Entity cannot be null");
      return this.getScores(((CraftEntity)entity).getHandle());
   }

   @Override
   public void resetScoresFor(Entity entity) throws IllegalArgumentException {
      Preconditions.checkArgument(entity != null, "Entity cannot be null");
      this.resetScores(((CraftEntity)entity).getHandle());
   }

   @Override
   public Team getEntityTeam(Entity entity) throws IllegalArgumentException {
      Preconditions.checkArgument(entity != null, "Entity cannot be null");
      return this.getEntryTeam(((CraftEntity)entity).getHandle().getScoreboardName());
   }

   public net.minecraft.world.scores.Scoreboard getHandle() {
      return this.board;
   }

   static ScoreHolder getScoreHolder(String entry) {
      return () -> entry;
   }

   static ScoreHolder getScoreHolder(OfflinePlayer player) {
      Preconditions.checkArgument(player != null, "OfflinePlayer cannot be null");
      return player instanceof CraftPlayer craft ? craft.getHandle() : getScoreHolder(player.getName());
   }
}
