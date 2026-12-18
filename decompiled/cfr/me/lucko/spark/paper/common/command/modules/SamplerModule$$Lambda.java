/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.command.modules;

import java.util.List;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.modules.SamplerModule;
import me.lucko.spark.paper.common.command.sender.CommandSender;

final class SamplerModule$$Lambda
implements Command.TabCompleter {
    private static transient /* synthetic */ String ljSRfIFiXf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SamplerModule$$Lambda() {
    }

    public List completions(SparkPlatform sparkPlatform, CommandSender commandSender, List list) {
        return SamplerModule.lambda$registerCommands$0(sparkPlatform, commandSender, list);
    }
}

