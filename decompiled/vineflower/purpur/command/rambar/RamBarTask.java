package purpur.command.rambar;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar$Color;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import purpur.PurpurConfig;
import purpur.command.BossBarTask;

public class RamBarTask extends BossBarTask {
   private static RamBarTask instance;
   private long allocated = 0L;
   private long used = 0L;
   private long xmx = 0L;
   private long xms = 0L;
   private float percent = 0.0F;
   private int tick = 0;

   public static RamBarTask instance() {
      if (instance == null) {
         instance = new RamBarTask();
      }

      return instance;
   }

   @Override
   public BossBar createBossBar() {
      return BossBar.bossBar(Component.text(""), 0.0F, instance().getBossBarColor(), PurpurConfig.commandRamBarProgressOverlay);
   }

   @Override
   public void updateBossBar(BossBar bossbar, Player player) {
      bossbar.progress(this.getBossBarProgress());
      bossbar.color(this.getBossBarColor());
      bossbar.name(
         MiniMessage.miniMessage()
            .deserialize(
               PurpurConfig.commandRamBarTitle,
               Placeholder.component("allocated", this.format(this.allocated)),
               Placeholder.component("used", this.format(this.used)),
               Placeholder.component("xmx", this.format(this.xmx)),
               Placeholder.component("xms", this.format(this.xms)),
               Placeholder.unparsed("percent", (int)(this.percent * 100.0F) + "%")
            )
      );
   }

   @Override
   public void run() {
      if (++this.tick >= PurpurConfig.commandRamBarTickInterval) {
         this.tick = 0;
         MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
         this.allocated = heap.getCommitted();
         this.used = heap.getUsed();
         this.xmx = heap.getMax();
         this.xms = heap.getInit();
         this.percent = Math.max(Math.min((float)this.used / (float)this.xmx, 1.0F), 0.0F);
         super.run();
      }
   }

   private float getBossBarProgress() {
      return this.percent;
   }

   private BossBar$Color getBossBarColor() {
      if (this.percent < 0.5F) {
         return PurpurConfig.commandRamBarProgressColorGood;
      } else {
         return this.percent < 0.75F ? PurpurConfig.commandRamBarProgressColorMedium : PurpurConfig.commandRamBarProgressColorLow;
      }
   }

   public Component format(long v) {
      String color;
      if (this.percent < 0.6F) {
         color = PurpurConfig.commandRamBarTextColorGood;
      } else if (this.percent < 0.85F) {
         color = PurpurConfig.commandRamBarTextColorMedium;
      } else {
         color = PurpurConfig.commandRamBarTextColorLow;
      }

      String value;
      if (v < 1024L) {
         value = v + "B";
      } else {
         int z = (63 - Long.numberOfLeadingZeros(v)) / 10;
         value = String.format("%.1f%s", (double)v / (1L << z * 10), "BKMGTPE".charAt(z));
      }

      return MiniMessage.miniMessage().deserialize(color, Placeholder.unparsed("text", value));
   }

   public long getAllocated() {
      return this.allocated;
   }

   public long getUsed() {
      return this.used;
   }

   public long getXmx() {
      return this.xmx;
   }

   public long getXms() {
      return this.xms;
   }

   public float getPercent() {
      return this.percent;
   }
}
