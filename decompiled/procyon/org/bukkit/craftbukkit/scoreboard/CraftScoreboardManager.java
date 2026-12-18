// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scoreboard;

import net.minecraft.world.scores.ScoreAccess;
import java.util.function.Consumer;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import java.util.Iterator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import java.util.HashSet;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.server.ServerScoreboard;
import org.spigotmc.AsyncCatcher;
import org.bukkit.craftbukkit.util.WeakCollection;
import net.minecraft.world.scores.Scoreboard;
import java.util.Collection;
import net.minecraft.server.MinecraftServer;
import org.bukkit.scoreboard.ScoreboardManager;

public final class CraftScoreboardManager implements ScoreboardManager
{
    private final CraftScoreboard mainScoreboard;
    private final MinecraftServer server;
    private final Collection<CraftScoreboard> scoreboards;
    
    public CraftScoreboardManager(final MinecraftServer server, final Scoreboard scoreboard) {
        this.scoreboards = new WeakCollection<CraftScoreboard>();
        this.mainScoreboard = new CraftScoreboard(scoreboard);
        this.mainScoreboard.registeredGlobally = true;
        this.server = server;
        this.scoreboards.add(this.mainScoreboard);
    }
    
    @Override
    public CraftScoreboard getMainScoreboard() {
        return this.mainScoreboard;
    }
    
    @Override
    public CraftScoreboard getNewScoreboard() {
        AsyncCatcher.catchOp("scoreboard creation");
        final CraftScoreboard scoreboard = new CraftScoreboard(new ServerScoreboard(this.server));
        if (GlobalConfiguration.get().scoreboards.trackPluginScoreboards) {
            scoreboard.registeredGlobally = true;
            this.scoreboards.add(scoreboard);
        }
        return scoreboard;
    }
    
    public void registerScoreboardForVanilla(final CraftScoreboard scoreboard) {
        AsyncCatcher.catchOp("scoreboard registration");
        this.scoreboards.add(scoreboard);
    }
    
    public CraftScoreboard getPlayerBoard(final CraftPlayer player) {
        final CraftScoreboard board = player.getScoreboardOverride();
        return (board == null) ? this.getMainScoreboard() : board;
    }
    
    public void setPlayerBoard(final CraftPlayer player, final CraftScoreboard scoreboard) {
        final Scoreboard oldBoard = this.getPlayerBoard(player).getHandle();
        final Scoreboard newBoard = scoreboard.getHandle();
        if (oldBoard == newBoard) {
            return;
        }
        if (scoreboard == this.mainScoreboard) {
            player.setScoreboardOverride(null);
        }
        else {
            player.setScoreboardOverride(scoreboard);
        }
        final ServerPlayer serverPlayer = player.getHandle();
        final HashSet<Objective> removed = new HashSet<Objective>();
        for (final DisplaySlot displaySlot : DisplaySlot.values()) {
            final Objective objective = oldBoard.getDisplayObjective(displaySlot);
            if (objective != null && !removed.contains(objective)) {
                serverPlayer.connection.send(new ClientboundSetObjectivePacket(objective, 1));
                removed.add(objective);
            }
        }
        for (final PlayerTeam team : oldBoard.getPlayerTeams()) {
            serverPlayer.connection.send(ClientboundSetPlayerTeamPacket.createRemovePacket(team));
        }
        this.server.getPlayerList().updateEntireScoreboard((ServerScoreboard)newBoard, player.getHandle());
    }
    
    public void removePlayer(final CraftPlayer player) {
        player.setScoreboardOverride(null);
    }
    
    public void forAllObjectives(final ObjectiveCriteria criteria, final ScoreHolder holder, final Consumer<ScoreAccess> consumer) {
        for (final CraftScoreboard scoreboard : this.scoreboards) {
            scoreboard.getHandle().forAllObjectives(criteria, holder, consumer);
        }
    }
}
