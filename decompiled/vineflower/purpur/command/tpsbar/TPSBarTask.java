package purpur.command.tpsbar;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar$Color;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import purpur.PurpurConfig;
import purpur.command.BossBarTask;

public class TPSBarTask extends BossBarTask {
   private static TPSBarTask instance;
   private double tps = 20.0;
   private double mspt = 0.0;
   private int tick = 0;

   public static TPSBarTask instance() {
      if (instance == null) {
         instance = new TPSBarTask();
      }

      return instance;
   }

   @Override
   public BossBar createBossBar() {
      return BossBar.bossBar(Component.text(""), 0.0F, instance().getBossBarColor(), PurpurConfig.commandTPSBarProgressOverlay);
   }

   @Override
   public void updateBossBar(BossBar bossbar, Player player) {
      bossbar.progress(this.getBossBarProgress());
      bossbar.color(this.getBossBarColor());
      bossbar.name(
         MiniMessage.miniMessage()
            .deserialize(
               PurpurConfig.commandTPSBarTitle,
               Placeholder.component("tps", this.getTPSColor()),
               Placeholder.component("mspt", this.getMSPTColor()),
               Placeholder.component("ping", this.getPingColor(player.getPing()))
            )
      );
   }

   @Override
   public void run() {
      if (++this.tick >= PurpurConfig.commandTPSBarTickInterval) {
         this.tick = 0;
         this.tps = Math.max(Math.min(Bukkit.getTPS()[0], 20.0), 0.0);
         this.mspt = Bukkit.getAverageTickTime();
         super.run();
      }
   }

   private float getBossBarProgress() {
      return PurpurConfig.commandTPSBarProgressFillMode == TPSBarTask.FillMode.MSPT
         ? Math.max(Math.min((float)this.mspt / 50.0F, 1.0F), 0.0F)
         : Math.max(Math.min((float)this.tps / 20.0F, 1.0F), 0.0F);
   }

   private BossBar$Color getBossBarColor() {
      if (this.isGood(PurpurConfig.commandTPSBarProgressFillMode)) {
         return PurpurConfig.commandTPSBarProgressColorGood;
      } else {
         return this.isMedium(PurpurConfig.commandTPSBarProgressFillMode)
            ? PurpurConfig.commandTPSBarProgressColorMedium
            : PurpurConfig.commandTPSBarProgressColorLow;
      }
   }

   private boolean isGood(TPSBarTask.FillMode mode) {
      return this.isGood(mode, 0);
   }

   private boolean isGood(TPSBarTask.FillMode mode, int ping) {
      if (mode == TPSBarTask.FillMode.MSPT) {
         return this.mspt < 40.0;
      } else if (mode == TPSBarTask.FillMode.TPS) {
         return this.tps >= 19.0;
      } else {
         return mode == TPSBarTask.FillMode.PING ? ping < 100 : false;
      }
   }

   private boolean isMedium(TPSBarTask.FillMode mode) {
      return this.isMedium(mode, 0);
   }

   private boolean isMedium(TPSBarTask.FillMode mode, int ping) {
      if (mode == TPSBarTask.FillMode.MSPT) {
         return this.mspt < 50.0;
      } else if (mode == TPSBarTask.FillMode.TPS) {
         return this.tps >= 15.0;
      } else {
         return mode == TPSBarTask.FillMode.PING ? ping < 200 : false;
      }
   }

   private Component getTPSColor() {
      String color;
      if (this.isGood(TPSBarTask.FillMode.TPS)) {
         color = PurpurConfig.commandTPSBarTextColorGood;
      } else if (this.isMedium(TPSBarTask.FillMode.TPS)) {
         color = PurpurConfig.commandTPSBarTextColorMedium;
      } else {
         color = PurpurConfig.commandTPSBarTextColorLow;
      }

      return MiniMessage.miniMessage().deserialize(color, Placeholder.parsed("text", String.format("%.2f", this.tps)));
   }

   private Component getMSPTColor() {
      String color;
      if (this.isGood(TPSBarTask.FillMode.MSPT)) {
         color = PurpurConfig.commandTPSBarTextColorGood;
      } else if (this.isMedium(TPSBarTask.FillMode.MSPT)) {
         color = PurpurConfig.commandTPSBarTextColorMedium;
      } else {
         color = PurpurConfig.commandTPSBarTextColorLow;
      }

      return MiniMessage.miniMessage().deserialize(color, Placeholder.parsed("text", String.format("%.2f", this.mspt)));
   }

   private Component getPingColor(int ping) {
      String color;
      if (this.isGood(TPSBarTask.FillMode.PING, ping)) {
         color = PurpurConfig.commandTPSBarTextColorGood;
      } else if (this.isMedium(TPSBarTask.FillMode.PING, ping)) {
         color = PurpurConfig.commandTPSBarTextColorMedium;
      } else {
         color = PurpurConfig.commandTPSBarTextColorLow;
      }

      return MiniMessage.miniMessage().deserialize(color, Placeholder.parsed("text", String.format("%s", ping)));
   }

   public enum FillMode {
      TPS,
      MSPT,
      PING;
   }
}
