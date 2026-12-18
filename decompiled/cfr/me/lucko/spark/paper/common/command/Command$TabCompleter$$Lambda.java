/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.command;

import java.util.List;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.sender.CommandSender;

final class Command$TabCompleter$$Lambda
implements Command.TabCompleter {
    private static transient /* synthetic */ String igIbPTBQnO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Command$TabCompleter$$Lambda() {
    }

    public List completions(SparkPlatform sparkPlatform, CommandSender commandSender, List list) {
        return Command.TabCompleter.lambda$empty$0(sparkPlatform, commandSender, list);
    }
}

