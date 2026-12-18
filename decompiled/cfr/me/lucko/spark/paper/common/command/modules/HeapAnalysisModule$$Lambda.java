/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.command.modules;

import java.util.List;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.modules.HeapAnalysisModule;
import me.lucko.spark.paper.common.command.sender.CommandSender;

final class HeapAnalysisModule$$Lambda
implements Command.TabCompleter {
    private static transient /* synthetic */ String bbARzuCvhU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HeapAnalysisModule$$Lambda() {
    }

    public List completions(SparkPlatform sparkPlatform, CommandSender commandSender, List list) {
        return HeapAnalysisModule.lambda$registerCommands$1(sparkPlatform, commandSender, list);
    }
}

