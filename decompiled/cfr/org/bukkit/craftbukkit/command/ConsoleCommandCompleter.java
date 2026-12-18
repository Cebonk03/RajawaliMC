/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.command;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import com.google.common.collect.ImmutableList;
import io.papermc.paper.console.BrigadierCommandCompleter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.stream.Collectors;
import net.minecraft.server.dedicated.DedicatedServer;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.util.Waitable;
import org.bukkit.event.server.TabCompleteEvent;
import org.jline.reader.Candidate;
import org.jline.reader.Completer;
import org.jline.reader.LineReader;
import org.jline.reader.ParsedLine;

public class ConsoleCommandCompleter
implements Completer {
    private final DedicatedServer server;
    private final BrigadierCommandCompleter brigadierCompleter;
    private static transient /* synthetic */ String pxWmvTjWsF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ConsoleCommandCompleter(DedicatedServer server) {
        this.server = server;
        this.brigadierCompleter = new BrigadierCommandCompleter(this.server);
    }

    @Override
    public void complete(LineReader reader, ParsedLine line, List<Candidate> candidates) {
        ImmutableList<AsyncTabCompleteEvent.Completion> completions;
        final CraftServer server = this.server.server;
        final String buffer = "/" + line.line();
        AsyncTabCompleteEvent event = new AsyncTabCompleteEvent(server.getConsoleSender(), buffer, true, null);
        event.callEvent();
        List<Object> list = completions = event.isCancelled() ? ImmutableList.of() : event.completions();
        if (event.isCancelled() || event.isHandled()) {
            if (!event.isCancelled() && TabCompleteEvent.getHandlerList().getRegisteredListeners().length > 0) {
                final ArrayList<AsyncTabCompleteEvent.Completion> finalCompletions = new ArrayList<AsyncTabCompleteEvent.Completion>(completions);
                Waitable<List<String>> syncCompletions = new Waitable<List<String>>(this){
                    private static transient /* synthetic */ String LkEswmrrgs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                    @Override
                    protected List<String> evaluate() {
                        TabCompleteEvent syncEvent = new TabCompleteEvent(server.getConsoleSender(), buffer, finalCompletions.stream().map(AsyncTabCompleteEvent.Completion::suggestion).collect(Collectors.toList()));
                        return syncEvent.callEvent() ? syncEvent.getCompletions() : ImmutableList.of();
                    }
                };
                server.getServer().processQueue.add(syncCompletions);
                try {
                    List legacyCompletions = (List)syncCompletions.get();
                    completions.removeIf(it -> !legacyCompletions.contains(it.suggestion()));
                    for (String completion : legacyCompletions) {
                        if (this.notNewSuggestion(completions, completion)) continue;
                        completions.add(AsyncTabCompleteEvent.Completion.completion(completion));
                    }
                }
                catch (InterruptedException | ExecutionException e1) {
                    e1.printStackTrace();
                }
            }
            this.addCompletions(reader, line, candidates, completions);
            return;
        }
        Waitable<List<String>> waitable = new Waitable<List<String>>(this){
            private static transient /* synthetic */ String JVruwEkOUE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            protected List<String> evaluate() {
                List<String> offers = server.getCommandMap().tabComplete(server.getConsoleSender(), buffer);
                TabCompleteEvent tabEvent = new TabCompleteEvent(server.getConsoleSender(), buffer, offers == null ? Collections.emptyList() : offers);
                server.getPluginManager().callEvent(tabEvent);
                return tabEvent.isCancelled() ? Collections.emptyList() : tabEvent.getCompletions();
            }
        };
        server.getServer().processQueue.add(waitable);
        try {
            List offers = (List)waitable.get();
            if (offers == null) {
                this.addCompletions(reader, line, candidates, Collections.emptyList());
                return;
            }
            this.addCompletions(reader, line, candidates, offers.stream().map(AsyncTabCompleteEvent.Completion::completion).collect(Collectors.toList()));
        }
        catch (ExecutionException e) {
            server.getLogger().log(Level.WARNING, "Unhandled exception when tab completing", e);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean notNewSuggestion(List<AsyncTabCompleteEvent.Completion> completions, String completion) {
        for (AsyncTabCompleteEvent.Completion it : completions) {
            if (!it.suggestion().equals(completion)) continue;
            return true;
        }
        return false;
    }

    private void addCompletions(LineReader reader, ParsedLine line, List<Candidate> candidates, List<AsyncTabCompleteEvent.Completion> existing) {
        this.brigadierCompleter.complete(reader, line, candidates, existing);
    }
}

