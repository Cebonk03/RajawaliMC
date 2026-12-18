package net.minecraft.server.players;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

public class SleepStatus {
   private int activePlayers;
   private int sleepingPlayers;

   public boolean areEnoughSleeping(int requiredSleepPercentage) {
      return this.sleepingPlayers >= this.sleepersNeeded(requiredSleepPercentage);
   }

   public boolean areEnoughDeepSleeping(int requiredSleepPercentage, List<ServerPlayer> sleepingPlayers) {
      int sleepingPlayersLongEnough = 0;
      boolean anyDeepSleep = false;
      int sleepersNeeded = this.sleepersNeeded(requiredSleepPercentage);
      int itr = 0;

      for (int len = sleepingPlayers.size(); itr < len; itr++) {
         ServerPlayer entityplayer = sleepingPlayers.get(itr);
         if (sleepingPlayersLongEnough < sleepersNeeded && (entityplayer.fauxSleeping || entityplayer.isSleepingLongEnough())) {
            sleepingPlayersLongEnough++;
         }

         if (!anyDeepSleep && entityplayer.isSleepingLongEnough()) {
            anyDeepSleep = true;
         }
      }

      return anyDeepSleep && sleepingPlayersLongEnough >= this.sleepersNeeded(requiredSleepPercentage);
   }

   public int sleepersNeeded(int requiredSleepPercentage) {
      return Math.max(1, Mth.ceil(this.activePlayers * requiredSleepPercentage / 100.0F));
   }

   public void removeAllSleepers() {
      this.sleepingPlayers = 0;
   }

   public int amountSleeping() {
      return this.sleepingPlayers;
   }

   public boolean update(List<ServerPlayer> players) {
      int i = this.activePlayers;
      int i1 = this.sleepingPlayers;
      this.activePlayers = 0;
      this.sleepingPlayers = 0;
      boolean anySleep = false;
      int itr = 0;

      for (int len = players.size(); itr < len; itr++) {
         ServerPlayer serverPlayer = players.get(itr);
         if (!serverPlayer.isSpectator()) {
            this.activePlayers++;
            if (serverPlayer.fauxSleeping || serverPlayer.isSleeping()) {
               this.sleepingPlayers++;
            }

            if (!anySleep && serverPlayer.isSleeping()) {
               anySleep = true;
            }
         }
      }

      return anySleep && (i1 > 0 || this.sleepingPlayers > 0) && (i != this.activePlayers || i1 != this.sleepingPlayers);
   }
}
