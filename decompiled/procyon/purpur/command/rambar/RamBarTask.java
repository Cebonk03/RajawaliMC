// 
// Decompiled by Procyon v0.6.0
// 

package purpur.command.rambar;

import java.lang.management.MemoryUsage;
import java.lang.management.ManagementFactory;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import purpur.PurpurConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.bossbar.BossBar;
import purpur.command.BossBarTask;

public class RamBarTask extends BossBarTask
{
    private static RamBarTask instance;
    private long allocated;
    private long used;
    private long xmx;
    private long xms;
    private float percent;
    private int tick;
    
    public RamBarTask() {
        this.allocated = 0L;
        this.used = 0L;
        this.xmx = 0L;
        this.xms = 0L;
        this.percent = 0.0f;
        this.tick = 0;
    }
    
    public static RamBarTask instance() {
        if (RamBarTask.instance == null) {
            RamBarTask.instance = new RamBarTask();
        }
        return RamBarTask.instance;
    }
    
    @Override
    public BossBar createBossBar() {
        return BossBar.bossBar((Component)Component.text(""), 0.0f, instance().getBossBarColor(), PurpurConfig.commandRamBarProgressOverlay);
    }
    
    @Override
    public void updateBossBar(final BossBar bossbar, final Player player) {
        bossbar.progress(this.getBossBarProgress());
        bossbar.color(this.getBossBarColor());
        bossbar.name(MiniMessage.miniMessage().deserialize(PurpurConfig.commandRamBarTitle, Placeholder.component("allocated", (ComponentLike)this.format(this.allocated)), Placeholder.component("used", (ComponentLike)this.format(this.used)), Placeholder.component("xmx", (ComponentLike)this.format(this.xmx)), Placeholder.component("xms", (ComponentLike)this.format(this.xms)), Placeholder.unparsed("percent", "" + (int)(this.percent * 100.0f))));
    }
    
    @Override
    public void run() {
        if (++this.tick < PurpurConfig.commandRamBarTickInterval) {
            return;
        }
        this.tick = 0;
        final MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        this.allocated = heap.getCommitted();
        this.used = heap.getUsed();
        this.xmx = heap.getMax();
        this.xms = heap.getInit();
        this.percent = Math.max(Math.min(this.used / (float)this.xmx, 1.0f), 0.0f);
        super.run();
    }
    
    private float getBossBarProgress() {
        return this.percent;
    }
    
    private BossBar.Color getBossBarColor() {
        if (this.percent < 0.5f) {
            return PurpurConfig.commandRamBarProgressColorGood;
        }
        if (this.percent < 0.75f) {
            return PurpurConfig.commandRamBarProgressColorMedium;
        }
        return PurpurConfig.commandRamBarProgressColorLow;
    }
    
    public Component format(final long v) {
        String color;
        if (this.percent < 0.6f) {
            color = PurpurConfig.commandRamBarTextColorGood;
        }
        else if (this.percent < 0.85f) {
            color = PurpurConfig.commandRamBarTextColorMedium;
        }
        else {
            color = PurpurConfig.commandRamBarTextColorLow;
        }
        String value;
        if (v < 1024L) {
            value = "" + v;
        }
        else {
            final int z = (63 - Long.numberOfLeadingZeros(v)) / 10;
            value = String.format("%.1f%s", v / (double)(1L << z * 10), "BKMGTPE".charAt(z));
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
