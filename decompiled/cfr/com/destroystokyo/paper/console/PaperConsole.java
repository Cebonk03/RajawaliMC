/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.console;

import io.papermc.paper.configuration.GlobalConfiguration;
import io.papermc.paper.console.BrigadierCommandHighlighter;
import io.papermc.paper.console.BrigadierCompletionMatcher;
import io.papermc.paper.console.BrigadierConsoleParser;
import java.nio.file.Paths;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecrell.terminalconsole.SimpleTerminalConsole;
import org.bukkit.craftbukkit.command.ConsoleCommandCompleter;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;

public final class PaperConsole
extends SimpleTerminalConsole {
    private final DedicatedServer server;
    private static transient /* synthetic */ String xKrFAfrevz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperConsole(DedicatedServer server) {
        this.server = server;
    }

    @Override
    protected LineReader buildReader(LineReaderBuilder builder) {
        builder.appName("Paper").variable("history-file", Paths.get(".console_history", new String[0])).completer(new ConsoleCommandCompleter(this.server)).option(LineReader.Option.COMPLETE_IN_WORD, true);
        if (GlobalConfiguration.get().console.enableBrigadierHighlighting) {
            builder.highlighter(new BrigadierCommandHighlighter(this.server));
        }
        if (GlobalConfiguration.get().console.enableBrigadierCompletions) {
            System.setProperty("org.jline.reader.support.parsedline", "true");
            builder.parser(new BrigadierConsoleParser(this.server));
            builder.completionMatcher(new BrigadierCompletionMatcher());
        }
        return super.buildReader(builder);
    }

    @Override
    protected boolean isRunning() {
        return !this.server.isStopped() && this.server.isRunning();
    }

    @Override
    protected void runCommand(String command) {
        this.server.handleConsoleInput(command, this.server.createCommandSourceStack());
    }

    @Override
    protected void shutdown() {
        this.server.halt(false);
    }
}

