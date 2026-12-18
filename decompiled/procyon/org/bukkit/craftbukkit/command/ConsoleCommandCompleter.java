// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.command;

import java.util.Iterator;
import java.util.logging.Level;
import org.bukkit.event.Event;
import java.util.Collections;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.util.Waitable;
import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.event.server.TabCompleteEvent;
import com.google.common.collect.ImmutableList;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import org.jline.reader.Candidate;
import java.util.List;
import org.jline.reader.ParsedLine;
import org.jline.reader.LineReader;
import io.papermc.paper.console.BrigadierCommandCompleter;
import net.minecraft.server.dedicated.DedicatedServer;
import org.jline.reader.Completer;

public class ConsoleCommandCompleter implements Completer
{
    private final DedicatedServer server;
    private final BrigadierCommandCompleter brigadierCompleter;
    
    public ConsoleCommandCompleter(final DedicatedServer server) {
        this.server = server;
        this.brigadierCompleter = new BrigadierCommandCompleter(this.server);
    }
    
    @Override
    public void complete(final LineReader reader, final ParsedLine line, final List<Candidate> candidates) {
        final CraftServer server = this.server.server;
        final String buffer = "/" + line.line();
        final AsyncTabCompleteEvent event = new AsyncTabCompleteEvent(server.getConsoleSender(), buffer, true, null);
        event.callEvent();
        final List<AsyncTabCompleteEvent.Completion> completions = (List<AsyncTabCompleteEvent.Completion>)(event.isCancelled() ? ImmutableList.of() : event.completions());
        if (event.isCancelled() || event.isHandled()) {
            if (!event.isCancelled() && TabCompleteEvent.getHandlerList().getRegisteredListeners().length > 0) {
                final List<AsyncTabCompleteEvent.Completion> finalCompletions = new ArrayList<AsyncTabCompleteEvent.Completion>(completions);
                final Waitable<List<String>> syncCompletions = new Waitable<List<String>>(this) {
                    @Override
                    protected List<String> evaluate() {
                        final TabCompleteEvent syncEvent = new TabCompleteEvent(server.getConsoleSender(), buffer, (List<String>)finalCompletions.stream().map(AsyncTabCompleteEvent.Completion::suggestion).collect(Collectors.toList()));
                        return (List<String>)(syncEvent.callEvent() ? syncEvent.getCompletions() : ImmutableList.of());
                    }
                };
                server.getServer().processQueue.add(syncCompletions);
                try {
                    final List<String> legacyCompletions = syncCompletions.get();
                    completions.removeIf(it -> !legacyCompletions.contains(it.suggestion()));
                    for (final String completion : legacyCompletions) {
                        if (this.notNewSuggestion(completions, completion)) {
                            continue;
                        }
                        completions.add(AsyncTabCompleteEvent.Completion.completion(completion));
                    }
                }
                catch (final InterruptedException | ExecutionException e1) {
                    e1.printStackTrace();
                }
            }
            this.addCompletions(reader, line, candidates, completions);
            return;
        }
        final Waitable<List<String>> waitable = new Waitable<List<String>>(this) {
            @Override
            protected List<String> evaluate() {
                final List<String> offers = server.getCommandMap().tabComplete(server.getConsoleSender(), buffer);
                final TabCompleteEvent tabEvent = new TabCompleteEvent(server.getConsoleSender(), buffer, (offers == null) ? Collections.emptyList() : offers);
                server.getPluginManager().callEvent(tabEvent);
                return tabEvent.isCancelled() ? Collections.emptyList() : tabEvent.getCompletions();
            }
        };
        server.getServer().processQueue.add(waitable);
        try {
            final List<String> offers = waitable.get();
            if (offers == null) {
                this.addCompletions(reader, line, candidates, Collections.emptyList());
                return;
            }
            this.addCompletions(reader, line, candidates, (List<AsyncTabCompleteEvent.Completion>)offers.stream().map((Function<? super Object, ?>)AsyncTabCompleteEvent.Completion::completion).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
        }
        catch (final ExecutionException e2) {
            server.getLogger().log(Level.WARNING, "Unhandled exception when tab completing", e2);
        }
        catch (final InterruptedException e3) {
            Thread.currentThread().interrupt();
        }
    }
    
    private boolean notNewSuggestion(final List<AsyncTabCompleteEvent.Completion> completions, final String completion) {
        for (final AsyncTabCompleteEvent.Completion it : completions) {
            if (it.suggestion().equals(completion)) {
                return true;
            }
        }
        return false;
    }
    
    private void addCompletions(final LineReader reader, final ParsedLine line, final List<Candidate> candidates, final List<AsyncTabCompleteEvent.Completion> existing) {
        this.brigadierCompleter.complete(reader, line, candidates, existing);
    }
}
