// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.command.modules;

import me.lucko.spark.paper.common.command.Arguments;
import me.lucko.spark.paper.common.command.CommandResponseHandler;
import java.util.List;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.tick.TickHook;
import me.lucko.spark.paper.common.command.tabcomplete.TabCompleter;
import me.lucko.spark.paper.common.monitor.tick.ReportPredicate;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import me.lucko.spark.paper.common.command.Command;
import java.util.function.Consumer;
import me.lucko.spark.paper.common.monitor.tick.TickMonitor;
import me.lucko.spark.paper.common.command.CommandModule;

public class TickMonitoringModule implements CommandModule
{
    private TickMonitor activeTickMonitor;
    
    public TickMonitoringModule() {
        this.activeTickMonitor = null;
    }
    
    @Override
    public void close() {
        if (this.activeTickMonitor != null) {
            this.activeTickMonitor.close();
            this.activeTickMonitor = null;
        }
    }
    
    @Override
    public void registerCommands(final Consumer<Command> consumer) {
        consumer.accept(Command.builder().aliases("tickmonitor", "tickmonitoring").argumentUsage("threshold", "percentage increase").argumentUsage("threshold-tick", "tick duration").argumentUsage("without-gc", null).executor((platform, sender, resp, arguments) -> {
            final TickHook tickHook = platform.getTickHook();
            if (tickHook == null) {
                resp.replyPrefixed(Component.text("Not supported!", NamedTextColor.RED));
            }
            else if (this.activeTickMonitor == null) {
                arguments.intFlag("threshold");
                final int n;
                final int threshold;
                ReportPredicate reportPredicate;
                if ((threshold = n) != -1) {
                    reportPredicate = (ReportPredicate)new ReportPredicate.PercentageChangeGt((double)threshold);
                }
                else {
                    arguments.intFlag("threshold-tick");
                    final int n2;
                    final int threshold2;
                    if ((threshold2 = n2) != -1) {
                        reportPredicate = (ReportPredicate)new ReportPredicate.DurationGt((double)threshold2);
                    }
                    else {
                        reportPredicate = (ReportPredicate)new ReportPredicate.PercentageChangeGt(100.0);
                    }
                }
                new ReportingTickMonitor(platform, resp, tickHook, reportPredicate, !arguments.boolFlag("without-gc"));
                final ReportingTickMonitor activeTickMonitor;
                (this.activeTickMonitor = activeTickMonitor).start();
            }
            else {
                this.close();
                resp.broadcastPrefixed(Component.text("Tick monitor disabled."));
            }
        }).tabCompleter((platform, sender, arguments) -> TabCompleter.completeForOpts(arguments, new String[] { "--threshold", "--threshold-tick", "--without-gc" })).build());
    }
    
    private static class ReportingTickMonitor extends TickMonitor
    {
        private final CommandResponseHandler resp;
        
        ReportingTickMonitor(final SparkPlatform platform, final CommandResponseHandler resp, final TickHook tickHook, final ReportPredicate reportPredicate, final boolean monitorGc) {
            super(platform, tickHook, reportPredicate, monitorGc);
            this.resp = resp;
        }
        
        @Override
        protected void sendMessage(final Component message) {
            this.resp.broadcastPrefixed(message);
        }
    }
}
