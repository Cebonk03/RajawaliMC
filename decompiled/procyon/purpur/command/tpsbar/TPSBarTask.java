// 
// Decompiled by Procyon v0.6.0
// 

package purpur.command.tpsbar;

import org.bukkit.Bukkit;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import purpur.PurpurConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.bossbar.BossBar;
import purpur.command.BossBarTask;

public class TPSBarTask extends BossBarTask
{
    private static TPSBarTask instance;
    private double tps;
    private double mspt;
    private int tick;
    
    public TPSBarTask() {
        this.tps = 20.0;
        this.mspt = 0.0;
        this.tick = 0;
    }
    
    public static TPSBarTask instance() {
        if (TPSBarTask.instance == null) {
            TPSBarTask.instance = new TPSBarTask();
        }
        return TPSBarTask.instance;
    }
    
    @Override
    public BossBar createBossBar() {
        return BossBar.bossBar((Component)Component.text(""), 0.0f, instance().getBossBarColor(), PurpurConfig.commandTPSBarProgressOverlay);
    }
    
    @Override
    public void updateBossBar(final BossBar bossbar, final Player player) {
        bossbar.progress(this.getBossBarProgress());
        bossbar.color(this.getBossBarColor());
        bossbar.name(MiniMessage.miniMessage().deserialize(PurpurConfig.commandTPSBarTitle, Placeholder.component("tps", (ComponentLike)this.getTPSColor()), Placeholder.component("mspt", (ComponentLike)this.getMSPTColor()), Placeholder.component("ping", (ComponentLike)this.getPingColor(player.getPing()))));
    }
    
    @Override
    public void run() {
        if (++this.tick < PurpurConfig.commandTPSBarTickInterval) {
            return;
        }
        this.tick = 0;
        this.tps = Math.max(Math.min(Bukkit.getTPS()[0], 20.0), 0.0);
        this.mspt = Bukkit.getAverageTickTime();
        super.run();
    }
    
    private float getBossBarProgress() {
        if (PurpurConfig.commandTPSBarProgressFillMode == FillMode.MSPT) {
            return Math.max(Math.min((float)this.mspt / 50.0f, 1.0f), 0.0f);
        }
        return Math.max(Math.min((float)this.tps / 20.0f, 1.0f), 0.0f);
    }
    
    private BossBar.Color getBossBarColor() {
        if (this.isGood(PurpurConfig.commandTPSBarProgressFillMode)) {
            return PurpurConfig.commandTPSBarProgressColorGood;
        }
        if (this.isMedium(PurpurConfig.commandTPSBarProgressFillMode)) {
            return PurpurConfig.commandTPSBarProgressColorMedium;
        }
        return PurpurConfig.commandTPSBarProgressColorLow;
    }
    
    private boolean isGood(final FillMode mode) {
        return this.isGood(mode, 0);
    }
    
    private boolean isGood(final FillMode mode, final int ping) {
        if (mode == FillMode.MSPT) {
            return this.mspt < 40.0;
        }
        if (mode == FillMode.TPS) {
            return this.tps >= 19.0;
        }
        return mode == FillMode.PING && ping < 100;
    }
    
    private boolean isMedium(final FillMode mode) {
        return this.isMedium(mode, 0);
    }
    
    private boolean isMedium(final FillMode mode, final int ping) {
        if (mode == FillMode.MSPT) {
            return this.mspt < 50.0;
        }
        if (mode == FillMode.TPS) {
            return this.tps >= 15.0;
        }
        return mode == FillMode.PING && ping < 200;
    }
    
    private Component getTPSColor() {
        String color;
        if (this.isGood(FillMode.TPS)) {
            color = PurpurConfig.commandTPSBarTextColorGood;
        }
        else if (this.isMedium(FillMode.TPS)) {
            color = PurpurConfig.commandTPSBarTextColorMedium;
        }
        else {
            color = PurpurConfig.commandTPSBarTextColorLow;
        }
        return MiniMessage.miniMessage().deserialize(color, Placeholder.parsed("text", String.format("%.2f", this.tps)));
    }
    
    private Component getMSPTColor() {
        String color;
        if (this.isGood(FillMode.MSPT)) {
            color = PurpurConfig.commandTPSBarTextColorGood;
        }
        else if (this.isMedium(FillMode.MSPT)) {
            color = PurpurConfig.commandTPSBarTextColorMedium;
        }
        else {
            color = PurpurConfig.commandTPSBarTextColorLow;
        }
        return MiniMessage.miniMessage().deserialize(color, Placeholder.parsed("text", String.format("%.2f", this.mspt)));
    }
    
    private Component getPingColor(final int ping) {
        String color;
        if (this.isGood(FillMode.PING, ping)) {
            color = PurpurConfig.commandTPSBarTextColorGood;
        }
        else if (this.isMedium(FillMode.PING, ping)) {
            color = PurpurConfig.commandTPSBarTextColorMedium;
        }
        else {
            color = PurpurConfig.commandTPSBarTextColorLow;
        }
        return MiniMessage.miniMessage().deserialize(color, Placeholder.parsed("text", String.format("%s", ping)));
    }
    
    public enum FillMode
    {
        TPS, 
        MSPT, 
        PING;
    }
}
