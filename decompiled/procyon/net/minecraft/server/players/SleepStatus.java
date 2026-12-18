// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;

public class SleepStatus
{
    private int activePlayers;
    private int sleepingPlayers;
    
    public boolean areEnoughSleeping(final int requiredSleepPercentage) {
        return this.sleepingPlayers >= this.sleepersNeeded(requiredSleepPercentage);
    }
    
    public boolean areEnoughDeepSleeping(final int requiredSleepPercentage, final List<ServerPlayer> sleepingPlayers) {
        int sleepingPlayersLongEnough = 0;
        boolean anyDeepSleep = false;
        final int sleepersNeeded = this.sleepersNeeded(requiredSleepPercentage);
        for (int itr = 0, len = sleepingPlayers.size(); itr < len; ++itr) {
            final ServerPlayer entityplayer = sleepingPlayers.get(itr);
            if (sleepingPlayersLongEnough < sleepersNeeded && (entityplayer.fauxSleeping || entityplayer.isSleepingLongEnough())) {
                ++sleepingPlayersLongEnough;
            }
            if (!anyDeepSleep && entityplayer.isSleepingLongEnough()) {
                anyDeepSleep = true;
            }
        }
        return anyDeepSleep && sleepingPlayersLongEnough >= this.sleepersNeeded(requiredSleepPercentage);
    }
    
    public int sleepersNeeded(final int requiredSleepPercentage) {
        return Math.max(1, Mth.ceil(this.activePlayers * requiredSleepPercentage / 100.0f));
    }
    
    public void removeAllSleepers() {
        this.sleepingPlayers = 0;
    }
    
    public int amountSleeping() {
        return this.sleepingPlayers;
    }
    
    public boolean update(final List<ServerPlayer> players) {
        final int i = this.activePlayers;
        final int i2 = this.sleepingPlayers;
        this.activePlayers = 0;
        this.sleepingPlayers = 0;
        boolean anySleep = false;
        for (int itr = 0, len = players.size(); itr < len; ++itr) {
            final ServerPlayer serverPlayer = players.get(itr);
            if (!serverPlayer.isSpectator()) {
                ++this.activePlayers;
                if (serverPlayer.fauxSleeping || serverPlayer.isSleeping()) {
                    ++this.sleepingPlayers;
                }
                if (!anySleep && serverPlayer.isSleeping()) {
                    anySleep = true;
                }
            }
        }
        return anySleep && (i2 > 0 || this.sleepingPlayers > 0) && (i != this.activePlayers || i2 != this.sleepingPlayers);
    }
}
