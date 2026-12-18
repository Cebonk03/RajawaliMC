// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.console;

import org.jline.reader.CompletionMatcher;
import io.papermc.paper.console.BrigadierCompletionMatcher;
import org.jline.reader.Parser;
import io.papermc.paper.console.BrigadierConsoleParser;
import org.jline.reader.Highlighter;
import io.papermc.paper.console.BrigadierCommandHighlighter;
import io.papermc.paper.configuration.GlobalConfiguration;
import org.jline.reader.Completer;
import org.bukkit.craftbukkit.command.ConsoleCommandCompleter;
import java.nio.file.Paths;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecrell.terminalconsole.SimpleTerminalConsole;

public final class PaperConsole extends SimpleTerminalConsole
{
    private final DedicatedServer server;
    
    public PaperConsole(final DedicatedServer server) {
        this.server = server;
    }
    
    @Override
    protected LineReader buildReader(final LineReaderBuilder builder) {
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
    protected void runCommand(final String command) {
        this.server.handleConsoleInput(command, this.server.createCommandSourceStack());
    }
    
    @Override
    protected void shutdown() {
        this.server.halt(false);
    }
}
