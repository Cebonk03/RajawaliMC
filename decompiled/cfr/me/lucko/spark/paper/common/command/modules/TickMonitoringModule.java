/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.command.modules;

import java.util.function.Consumer;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.CommandModule;
import me.lucko.spark.paper.common.command.CommandResponseHandler;
import me.lucko.spark.paper.common.command.tabcomplete.TabCompleter;
import me.lucko.spark.paper.common.monitor.tick.ReportPredicate;
import me.lucko.spark.paper.common.monitor.tick.TickMonitor;
import me.lucko.spark.paper.common.tick.TickHook;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;

public class TickMonitoringModule
implements CommandModule {
    private TickMonitor activeTickMonitor = null;
    private static transient /* synthetic */ String BnJnusxjsN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void close() {
        if (this.activeTickMonitor != null) {
            this.activeTickMonitor.close();
            this.activeTickMonitor = null;
        }
    }

    @Override
    public void registerCommands(Consumer<Command> consumer) {
        consumer.accept(Command.builder().aliases("tickmonitor", "tickmonitoring").argumentUsage("threshold", "percentage increase").argumentUsage("threshold-tick", "tick duration").argumentUsage("without-gc", null).executor((platform, sender, resp, arguments) -> {
            TickHook tickHook = platform.getTickHook();
            if (tickHook == null) {
                resp.replyPrefixed(Component.text("Not supported!", (TextColor)NamedTextColor.RED));
                return;
            }
            if (this.activeTickMonitor == null) {
                int threshold = arguments.intFlag("threshold");
                ReportPredicate reportPredicate = threshold != -1 ? new ReportPredicate.PercentageChangeGt(threshold) : ((threshold = arguments.intFlag("threshold-tick")) != -1 ? new ReportPredicate.DurationGt(threshold) : new ReportPredicate.PercentageChangeGt(100.0));
                this.activeTickMonitor = new ReportingTickMonitor(platform, resp, tickHook, reportPredicate, !arguments.boolFlag("without-gc"));
                this.activeTickMonitor.start();
            } else {
                this.close();
                resp.broadcastPrefixed(Component.text("Tick monitor disabled."));
            }
        }).tabCompleter((platform, sender, arguments) -> TabCompleter.completeForOpts(arguments, "--threshold", "--threshold-tick", "--without-gc")).build());
    }

    private static class ReportingTickMonitor
    extends TickMonitor {
        private final CommandResponseHandler resp;
        private static transient /* synthetic */ String lDCLYHvpwO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        ReportingTickMonitor(SparkPlatform platform, CommandResponseHandler resp, TickHook tickHook, ReportPredicate reportPredicate, boolean monitorGc) {
            super(platform, tickHook, reportPredicate, monitorGc);
            this.resp = resp;
        }

        @Override
        protected void sendMessage(Component message) {
            this.resp.broadcastPrefixed(message);
        }
    }
}

