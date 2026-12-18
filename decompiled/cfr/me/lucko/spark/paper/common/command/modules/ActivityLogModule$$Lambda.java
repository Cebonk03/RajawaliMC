/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.command.modules;

import java.util.List;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.modules.ActivityLogModule;
import me.lucko.spark.paper.common.command.sender.CommandSender;

final class ActivityLogModule$$Lambda
implements Command.TabCompleter {
    private static transient /* synthetic */ String TOfLThRahu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ActivityLogModule$$Lambda() {
    }

    public List completions(SparkPlatform sparkPlatform, CommandSender commandSender, List list) {
        return ActivityLogModule.lambda$registerCommands$2(sparkPlatform, commandSender, list);
    }
}

