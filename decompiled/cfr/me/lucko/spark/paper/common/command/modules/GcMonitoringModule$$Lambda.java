/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.command.modules;

import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Arguments;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.CommandResponseHandler;
import me.lucko.spark.paper.common.command.modules.GcMonitoringModule;
import me.lucko.spark.paper.common.command.sender.CommandSender;

final class GcMonitoringModule$$Lambda
implements Command.Executor {
    private final GcMonitoringModule arg$1;
    private static transient /* synthetic */ String yJBmpAQHbf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GcMonitoringModule$$Lambda(GcMonitoringModule gcMonitoringModule) {
        this.arg$1 = gcMonitoringModule;
    }

    @Override
    public void execute(SparkPlatform sparkPlatform, CommandSender commandSender, CommandResponseHandler commandResponseHandler, Arguments arguments) {
        this.arg$1.lambda$registerCommands$1(sparkPlatform, commandSender, commandResponseHandler, arguments);
    }
}

