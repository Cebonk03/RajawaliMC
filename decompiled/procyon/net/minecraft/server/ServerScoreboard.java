// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.waypoints.WaypointTransmitter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerScoreEntry;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import java.util.Optional;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.ScoreboardSaveData;
import com.google.common.collect.Sets;
import net.minecraft.world.scores.Objective;
import java.util.Set;
import net.minecraft.world.scores.Scoreboard;

public class ServerScoreboard extends Scoreboard
{
    private final MinecraftServer server;
    private final Set<Objective> trackedObjectives;
    private boolean dirty;
    
    public ServerScoreboard(final MinecraftServer server) {
        this.trackedObjectives = (Set<Objective>)Sets.newHashSet();
        this.server = server;
    }
    
    public void load(final ScoreboardSaveData.Packed packed) {
        packed.objectives().forEach(packed1 -> this.loadObjective(packed1));
        packed.scores().forEach(packedScore -> this.loadPlayerScore(packedScore));
        packed.displaySlots().forEach((displaySlot, string) -> {
            final Objective objective = this.getObjective(string);
            this.setDisplayObjective(displaySlot, objective);
            return;
        });
        packed.teams().forEach(packed1 -> this.loadPlayerTeam(packed1));
    }
    
    private ScoreboardSaveData.Packed store() {
        return new ScoreboardSaveData.Packed(this.packObjectives(), this.packPlayerScores(), this.packDisplaySlots(), this.packPlayerTeams());
    }
    
    @Override
    protected void onScoreChanged(final ScoreHolder scoreHolder, final Objective objective, final Score score) {
        super.onScoreChanged(scoreHolder, objective, score);
        if (this.trackedObjectives.contains(objective)) {
            this.broadcastAll(new ClientboundSetScorePacket(scoreHolder.getScoreboardName(), objective.getName(), score.value(), Optional.ofNullable(score.display()), Optional.ofNullable(score.numberFormat())));
        }
        this.setDirty();
    }
    
    @Override
    protected void onScoreLockChanged(final ScoreHolder scoreHolder, final Objective objective) {
        super.onScoreLockChanged(scoreHolder, objective);
        this.setDirty();
    }
    
    @Override
    public void onPlayerRemoved(final ScoreHolder scoreHolder) {
        super.onPlayerRemoved(scoreHolder);
        this.broadcastAll(new ClientboundResetScorePacket(scoreHolder.getScoreboardName(), null));
        this.setDirty();
    }
    
    @Override
    public void onPlayerScoreRemoved(final ScoreHolder scoreHolder, final Objective objective) {
        super.onPlayerScoreRemoved(scoreHolder, objective);
        if (this.trackedObjectives.contains(objective)) {
            this.broadcastAll(new ClientboundResetScorePacket(scoreHolder.getScoreboardName(), objective.getName()));
        }
        this.setDirty();
    }
    
    @Override
    public void setDisplayObjective(final DisplaySlot slot, final Objective objective) {
        final Objective displayObjective = this.getDisplayObjective(slot);
        super.setDisplayObjective(slot, objective);
        if (displayObjective != objective && displayObjective != null) {
            if (this.getObjectiveDisplaySlotCount(displayObjective) > 0) {
                this.broadcastAll(new ClientboundSetDisplayObjectivePacket(slot, objective));
            }
            else {
                this.stopTrackingObjective(displayObjective);
            }
        }
        if (objective != null) {
            if (this.trackedObjectives.contains(objective)) {
                this.broadcastAll(new ClientboundSetDisplayObjectivePacket(slot, objective));
            }
            else {
                this.startTrackingObjective(objective);
            }
        }
        this.setDirty();
    }
    
    @Override
    public boolean addPlayerToTeam(final String playerName, final PlayerTeam team) {
        if (super.addPlayerToTeam(playerName, team)) {
            this.broadcastAll(ClientboundSetPlayerTeamPacket.createPlayerPacket(team, playerName, ClientboundSetPlayerTeamPacket.Action.ADD));
            this.updatePlayerWaypoint(playerName);
            this.setDirty();
            return true;
        }
        return false;
    }
    
    public boolean addPlayersToTeam(final Collection<String> players, final PlayerTeam team) {
        boolean anyAdded = false;
        for (final String playerName : players) {
            if (super.addPlayerToTeam(playerName, team)) {
                anyAdded = true;
            }
        }
        if (anyAdded) {
            this.broadcastAll(ClientboundSetPlayerTeamPacket.createMultiplePlayerPacket(team, players, ClientboundSetPlayerTeamPacket.Action.ADD));
            this.setDirty();
            return true;
        }
        return false;
    }
    
    @Override
    public void removePlayerFromTeam(final String playerName, final PlayerTeam team) {
        super.removePlayerFromTeam(playerName, team);
        this.broadcastAll(ClientboundSetPlayerTeamPacket.createPlayerPacket(team, playerName, ClientboundSetPlayerTeamPacket.Action.REMOVE));
        this.updatePlayerWaypoint(playerName);
        this.setDirty();
    }
    
    public void removePlayersFromTeam(final Collection<String> players, final PlayerTeam team) {
        for (final String playerName : players) {
            super.removePlayerFromTeam(playerName, team);
        }
        this.broadcastAll(ClientboundSetPlayerTeamPacket.createMultiplePlayerPacket(team, players, ClientboundSetPlayerTeamPacket.Action.REMOVE));
        this.setDirty();
    }
    
    @Override
    public void onObjectiveAdded(final Objective objective) {
        super.onObjectiveAdded(objective);
        this.setDirty();
    }
    
    @Override
    public void onObjectiveChanged(final Objective objective) {
        super.onObjectiveChanged(objective);
        if (this.trackedObjectives.contains(objective)) {
            this.broadcastAll(new ClientboundSetObjectivePacket(objective, 2));
        }
        this.setDirty();
    }
    
    @Override
    public void onObjectiveRemoved(final Objective objective) {
        super.onObjectiveRemoved(objective);
        if (this.trackedObjectives.contains(objective)) {
            this.stopTrackingObjective(objective);
        }
        this.setDirty();
    }
    
    @Override
    public void onTeamAdded(final PlayerTeam team) {
        super.onTeamAdded(team);
        this.broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, true));
        this.setDirty();
    }
    
    @Override
    public void onTeamChanged(final PlayerTeam team) {
        super.onTeamChanged(team);
        this.broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, false));
        this.updateTeamWaypoints(team);
        this.setDirty();
    }
    
    @Override
    public void onTeamRemoved(final PlayerTeam team) {
        super.onTeamRemoved(team);
        this.broadcastAll(ClientboundSetPlayerTeamPacket.createRemovePacket(team));
        this.updateTeamWaypoints(team);
        this.setDirty();
    }
    
    protected void setDirty() {
        this.dirty = true;
    }
    
    public void storeToSaveDataIfDirty(final ScoreboardSaveData saveData) {
        if (this.dirty) {
            this.dirty = false;
            saveData.setData(this.store());
        }
    }
    
    public List<Packet<?>> getStartTrackingPackets(final Objective objective) {
        final List<Packet<?>> list = (List<Packet<?>>)Lists.newArrayList();
        list.add(new ClientboundSetObjectivePacket(objective, 0));
        for (final DisplaySlot displaySlot : DisplaySlot.values()) {
            if (this.getDisplayObjective(displaySlot) == objective) {
                list.add(new ClientboundSetDisplayObjectivePacket(displaySlot, objective));
            }
        }
        for (final PlayerScoreEntry playerScoreEntry : this.listPlayerScores(objective)) {
            list.add(new ClientboundSetScorePacket(playerScoreEntry.owner(), objective.getName(), playerScoreEntry.value(), Optional.ofNullable(playerScoreEntry.display()), Optional.ofNullable(playerScoreEntry.numberFormatOverride())));
        }
        return list;
    }
    
    public void startTrackingObjective(final Objective objective) {
        final List<Packet<?>> startTrackingPackets = this.getStartTrackingPackets(objective);
        for (final ServerPlayer serverPlayer : this.server.getPlayerList().getPlayers()) {
            if (serverPlayer.getBukkitEntity().getScoreboard().getHandle() != this) {
                continue;
            }
            for (final Packet<?> packet : startTrackingPackets) {
                serverPlayer.connection.send(packet);
            }
        }
        this.trackedObjectives.add(objective);
    }
    
    public List<Packet<?>> getStopTrackingPackets(final Objective objective) {
        final List<Packet<?>> list = (List<Packet<?>>)Lists.newArrayList();
        list.add(new ClientboundSetObjectivePacket(objective, 1));
        for (final DisplaySlot displaySlot : DisplaySlot.values()) {
            if (this.getDisplayObjective(displaySlot) == objective) {
                list.add(new ClientboundSetDisplayObjectivePacket(displaySlot, objective));
            }
        }
        return list;
    }
    
    public void stopTrackingObjective(final Objective objective) {
        final List<Packet<?>> stopTrackingPackets = this.getStopTrackingPackets(objective);
        for (final ServerPlayer serverPlayer : this.server.getPlayerList().getPlayers()) {
            if (serverPlayer.getBukkitEntity().getScoreboard().getHandle() != this) {
                continue;
            }
            for (final Packet<?> packet : stopTrackingPackets) {
                serverPlayer.connection.send(packet);
            }
        }
        this.trackedObjectives.remove(objective);
    }
    
    public int getObjectiveDisplaySlotCount(final Objective objective) {
        int i = 0;
        for (final DisplaySlot displaySlot : DisplaySlot.values()) {
            if (this.getDisplayObjective(displaySlot) == objective) {
                ++i;
            }
        }
        return i;
    }
    
    private void updatePlayerWaypoint(final String playerName) {
        final ServerPlayer playerByName = this.server.getPlayerList().getPlayerByName(playerName);
        if (playerByName != null) {
            final ServerLevel level = playerByName.level();
            if (level.isLocatorBarEnabled) {
                level.getWaypointManager().remakeConnections(playerByName);
            }
        }
    }
    
    private void updateTeamWaypoints(final PlayerTeam team) {
        for (final ServerLevel serverLevel : this.server.levelsArray) {
            if (serverLevel.isLocatorBarEnabled) {
                for (final String playerName : team.getPlayers()) {
                    final ServerPlayer serverPlayer = this.server.getPlayerList().getPlayerByName(playerName);
                    if (serverPlayer != null) {
                        serverLevel.getWaypointManager().remakeConnections(serverPlayer);
                    }
                }
            }
        }
    }
    
    private void broadcastAll(final Packet<?> packet) {
        for (final ServerPlayer serverPlayer : this.server.getPlayerList().players) {
            if (serverPlayer.getBukkitEntity().getScoreboard().getHandle() == this) {
                serverPlayer.connection.send(packet);
            }
        }
    }
}
