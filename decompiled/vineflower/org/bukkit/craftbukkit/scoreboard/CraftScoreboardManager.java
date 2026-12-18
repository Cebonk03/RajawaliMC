package org.bukkit.craftbukkit.scoreboard;

import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.Collection;
import java.util.HashSet;
import java.util.function.Consumer;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.util.WeakCollection;
import org.bukkit.scoreboard.ScoreboardManager;
import org.spigotmc.AsyncCatcher;

public final class CraftScoreboardManager implements ScoreboardManager {
   private final CraftScoreboard mainScoreboard;
   private final MinecraftServer server;
   private final Collection<CraftScoreboard> scoreboards = new WeakCollection<>();

   public CraftScoreboardManager(MinecraftServer server, Scoreboard scoreboard) {
      this.mainScoreboard = new CraftScoreboard(scoreboard);
      this.mainScoreboard.registeredGlobally = true;
      this.server = server;
      this.scoreboards.add(this.mainScoreboard);
   }

   public CraftScoreboard getMainScoreboard() {
      return this.mainScoreboard;
   }

   public CraftScoreboard getNewScoreboard() {
      AsyncCatcher.catchOp("scoreboard creation");
      CraftScoreboard scoreboard = new CraftScoreboard(new ServerScoreboard(this.server));
      if (GlobalConfiguration.get().scoreboards.trackPluginScoreboards) {
         scoreboard.registeredGlobally = true;
         this.scoreboards.add(scoreboard);
      }

      return scoreboard;
   }

   public void registerScoreboardForVanilla(CraftScoreboard scoreboard) {
      AsyncCatcher.catchOp("scoreboard registration");
      this.scoreboards.add(scoreboard);
   }

   public CraftScoreboard getPlayerBoard(CraftPlayer player) {
      CraftScoreboard board = player.getScoreboardOverride();
      return board == null ? this.getMainScoreboard() : board;
   }

   public void setPlayerBoard(CraftPlayer player, CraftScoreboard scoreboard) {
      Scoreboard oldBoard = this.getPlayerBoard(player).getHandle();
      Scoreboard newBoard = scoreboard.getHandle();
      if (oldBoard != newBoard) {
         if (scoreboard == this.mainScoreboard) {
            player.setScoreboardOverride(null);
         } else {
            player.setScoreboardOverride(scoreboard);
         }

         ServerPlayer serverPlayer = player.getHandle();
         HashSet<Objective> removed = new HashSet<>();

         for (DisplaySlot displaySlot : DisplaySlot.values()) {
            Objective objective = oldBoard.getDisplayObjective(displaySlot);
            if (objective != null && !removed.contains(objective)) {
               serverPlayer.connection.send(new ClientboundSetObjectivePacket(objective, 1));
               removed.add(objective);
            }
         }

         for (PlayerTeam team : oldBoard.getPlayerTeams()) {
            serverPlayer.connection.send(ClientboundSetPlayerTeamPacket.createRemovePacket(team));
         }

         this.server.getPlayerList().updateEntireScoreboard((ServerScoreboard)newBoard, player.getHandle());
      }
   }

   public void removePlayer(CraftPlayer player) {
      player.setScoreboardOverride(null);
   }

   public void forAllObjectives(ObjectiveCriteria criteria, ScoreHolder holder, Consumer<ScoreAccess> consumer) {
      for (CraftScoreboard scoreboard : this.scoreboards) {
         scoreboard.getHandle().forAllObjectives(criteria, holder, consumer);
      }
   }
}
