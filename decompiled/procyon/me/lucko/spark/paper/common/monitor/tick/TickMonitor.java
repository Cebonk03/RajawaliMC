// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.tick;

import net.kyori.adventure.text.ComponentBuilder;
import com.sun.management.GarbageCollectionNotificationInfo;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.Component;
import java.util.DoubleSummaryStatistics;
import me.lucko.spark.paper.common.SparkPlatform;
import java.text.DecimalFormat;
import me.lucko.spark.paper.common.monitor.memory.GarbageCollectionMonitor;
import me.lucko.spark.paper.common.tick.TickHook;

public abstract class TickMonitor implements TickHook.Callback, GarbageCollectionMonitor.Listener, AutoCloseable
{
    private static final DecimalFormat DF;
    private final SparkPlatform platform;
    private final TickHook tickHook;
    private final int zeroTick;
    private final GarbageCollectionMonitor garbageCollectionMonitor;
    private final ReportPredicate reportPredicate;
    private TickMonitor.Phase phase;
    private volatile double lastTickTime;
    private final DoubleSummaryStatistics averageTickTimeCalc;
    private double averageTickTime;
    
    public TickMonitor(final SparkPlatform platform, final TickHook tickHook, final ReportPredicate reportPredicate, final boolean monitorGc) {
        this.phase = null;
        this.lastTickTime = 0.0;
        this.averageTickTimeCalc = new DoubleSummaryStatistics();
        this.platform = platform;
        this.tickHook = tickHook;
        this.zeroTick = tickHook.getCurrentTick();
        this.reportPredicate = reportPredicate;
        if (monitorGc) {
            (this.garbageCollectionMonitor = new GarbageCollectionMonitor()).addListener((GarbageCollectionMonitor.Listener)this);
        }
        else {
            this.garbageCollectionMonitor = null;
        }
    }
    
    public int getCurrentTick() {
        return this.tickHook.getCurrentTick() - this.zeroTick;
    }
    
    protected abstract void sendMessage(final Component p0);
    
    public void start() {
        this.tickHook.addCallback(this);
    }
    
    public void close() {
        this.tickHook.removeCallback(this);
        if (this.garbageCollectionMonitor != null) {
            this.garbageCollectionMonitor.close();
        }
    }
    
    @Override
    public void onTick(final int currentTick) {
        final double now = System.nanoTime() / 1000000.0;
        if (this.phase == null) {
            this.phase = TickMonitor.Phase.SETUP;
            this.lastTickTime = now;
            this.sendMessage(Component.text("Tick monitor started. Before the monitor becomes fully active, the server's average tick rate will be calculated over a period of 120 ticks (approx 6 seconds)."));
            return;
        }
        final double last = this.lastTickTime;
        final double tickDuration = now - last;
        this.lastTickTime = now;
        if (last == 0.0) {
            return;
        }
        if (this.phase == TickMonitor.Phase.SETUP) {
            this.averageTickTimeCalc.accept(tickDuration);
            if (this.averageTickTimeCalc.getCount() >= 120L) {
                this.platform.getPlugin().executeAsync(() -> {
                    this.sendMessage(Component.text("Analysis is now complete.", NamedTextColor.GOLD));
                    this.sendMessage(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).append(Component.text(">", NamedTextColor.WHITE))).append(Component.space())).append(Component.text("Max: "))).append(Component.text(TickMonitor.DF.format(this.averageTickTimeCalc.getMax())))).append(Component.text("ms"))).build());
                    this.sendMessage(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).append(Component.text(">", NamedTextColor.WHITE))).append(Component.space())).append(Component.text("Min: "))).append(Component.text(TickMonitor.DF.format(this.averageTickTimeCalc.getMin())))).append(Component.text("ms"))).build());
                    this.sendMessage(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).append(Component.text(">", NamedTextColor.WHITE))).append(Component.space())).append(Component.text("Average: "))).append(Component.text(TickMonitor.DF.format(this.averageTickTimeCalc.getAverage())))).append(Component.text("ms"))).build());
                    this.sendMessage(this.reportPredicate.monitoringStartMessage());
                    return;
                });
                this.averageTickTime = this.averageTickTimeCalc.getAverage();
                this.phase = TickMonitor.Phase.MONITORING;
            }
        }
        if (this.phase == TickMonitor.Phase.MONITORING) {
            final double increase = tickDuration - this.averageTickTime;
            final double percentageChange = increase * 100.0 / this.averageTickTime;
            if (this.reportPredicate.shouldReport(tickDuration, increase, percentageChange)) {
                this.platform.getPlugin().executeAsync(() -> this.sendMessage(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).append(Component.text("Tick "))).append(Component.text("#" + this.getCurrentTick(), NamedTextColor.DARK_GRAY))).append(Component.text(" lasted "))).append(Component.text(TickMonitor.DF.format(tickDuration), NamedTextColor.GOLD))).append(Component.text(" ms. "))).append(Component.text("("))).append(Component.text(TickMonitor.DF.format(percentageChange) + "%", NamedTextColor.GOLD))).append(Component.text(" increase from avg)"))).build()));
            }
        }
    }
    
    public void onGc(final GarbageCollectionNotificationInfo data) {
        if (this.phase == TickMonitor.Phase.SETUP) {
            this.lastTickTime = 0.0;
            return;
        }
        this.platform.getPlugin().executeAsync(() -> this.sendMessage(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).append(Component.text("Tick "))).append(Component.text("#" + this.getCurrentTick(), NamedTextColor.DARK_GRAY))).append(Component.text(" included "))).append(Component.text("GC", NamedTextColor.RED))).append(Component.text(" lasting "))).append(Component.text(TickMonitor.DF.format(data.getGcInfo().getDuration()), NamedTextColor.GOLD))).append(Component.text(" ms. (type = " + GarbageCollectionMonitor.getGcType(data) + ")"))).build()));
    }
    
    static {
        DF = new DecimalFormat("#.##");
    }
}
