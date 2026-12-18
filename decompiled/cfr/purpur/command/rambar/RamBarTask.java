/*
 * Decompiled with CFR 0.152.
 */
package purpur.command.rambar;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import purpur.PurpurConfig;
import purpur.command.BossBarTask;

public class RamBarTask
extends BossBarTask {
    private static RamBarTask instance;
    private long allocated = 0L;
    private long used = 0L;
    private long xmx = 0L;
    private long xms = 0L;
    private float percent = 0.0f;
    private int tick = 0;
    private static transient /* synthetic */ String FmnabWJppp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static RamBarTask instance() {
        if (instance == null) {
            instance = new RamBarTask();
        }
        return instance;
    }

    @Override
    public BossBar createBossBar() {
        return BossBar.bossBar(Component.text(""), 0.0f, RamBarTask.instance().getBossBarColor(), PurpurConfig.commandRamBarProgressOverlay);
    }

    @Override
    public void updateBossBar(BossBar bossbar, Player player) {
        bossbar.progress(this.getBossBarProgress());
        bossbar.color(this.getBossBarColor());
        bossbar.name(MiniMessage.miniMessage().deserialize(PurpurConfig.commandRamBarTitle, Placeholder.component("allocated", this.format(this.allocated)), Placeholder.component("used", this.format(this.used)), Placeholder.component("xmx", this.format(this.xmx)), Placeholder.component("xms", this.format(this.xms)), Placeholder.unparsed("percent", (int)(this.percent * 100.0f) + "%")));
    }

    @Override
    public void run() {
        if (++this.tick < PurpurConfig.commandRamBarTickInterval) {
            return;
        }
        this.tick = 0;
        MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        this.allocated = heap.getCommitted();
        this.used = heap.getUsed();
        this.xmx = heap.getMax();
        this.xms = heap.getInit();
        this.percent = Math.max(Math.min((float)this.used / (float)this.xmx, 1.0f), 0.0f);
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

    public Component format(long v) {
        Object value;
        String color = this.percent < 0.6f ? PurpurConfig.commandRamBarTextColorGood : (this.percent < 0.85f ? PurpurConfig.commandRamBarTextColorMedium : PurpurConfig.commandRamBarTextColorLow);
        if (v < 1024L) {
            value = v + "B";
        } else {
            int z = (63 - Long.numberOfLeadingZeros(v)) / 10;
            value = String.format("%.1f%s", (double)v / (double)(1L << z * 10), Character.valueOf("BKMGTPE".charAt(z)));
        }
        return MiniMessage.miniMessage().deserialize(color, (TagResolver)Placeholder.unparsed("text", (String)value));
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

