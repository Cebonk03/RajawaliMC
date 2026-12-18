// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.console;

import net.kyori.adventure.text.Component;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.chat.ComponentUtils;
import java.util.Iterator;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.Suggestion;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.StringReader;
import java.util.Collections;
import io.papermc.paper.configuration.GlobalConfiguration;
import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import org.jline.reader.Candidate;
import java.util.List;
import org.jline.reader.ParsedLine;
import org.jline.reader.LineReader;
import com.google.common.base.Suppliers;
import java.util.Objects;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.commands.CommandSourceStack;
import java.util.function.Supplier;

public final class BrigadierCommandCompleter
{
    private final Supplier<CommandSourceStack> commandSourceStack;
    private final DedicatedServer server;
    
    public BrigadierCommandCompleter(final DedicatedServer server) {
        this.server = server;
        final DedicatedServer server2 = this.server;
        Objects.requireNonNull(server2);
        this.commandSourceStack = Suppliers.memoize(server2::createCommandSourceStack);
    }
    
    public void complete(final LineReader reader, final ParsedLine line, final List<Candidate> candidates, final List<AsyncTabCompleteEvent.Completion> existing) {
        if (this.server.overworld() == null) {
            return;
        }
        if (!GlobalConfiguration.get().console.enableBrigadierCompletions) {
            this.addCandidates(candidates, Collections.emptyList(), existing, new ParseContext(line.line(), 0));
            return;
        }
        final CommandDispatcher<CommandSourceStack> dispatcher = this.server.getCommands().getDispatcher();
        final ParseResults<CommandSourceStack> results = dispatcher.parse(new StringReader(line.line()), this.commandSourceStack.get());
        final Supplier<CompletableFuture> supplier = () -> dispatcher.getCompletionSuggestions(results, line.cursor());
        final DedicatedServer server = this.server;
        Objects.requireNonNull(server);
        this.addCandidates(candidates, CompletableFuture.supplyAsync((Supplier<Object>)supplier, server::scheduleOnMain).thenCompose((Function<? super Object, ? extends CompletionStage<Object>>)Function.identity()).join().getList(), existing, new ParseContext(line.line(), results.getContext().findSuggestionContext(line.cursor()).startPos));
    }
    
    private void addCandidates(final List<Candidate> candidates, final List<Suggestion> brigSuggestions, final List<AsyncTabCompleteEvent.Completion> existing, final ParseContext context) {
        brigSuggestions.forEach(it -> {
            if (it.getText().isEmpty()) {
                return;
            }
            else {
                candidates.add(toCandidate(it, context));
                return;
            }
        });
        for (final AsyncTabCompleteEvent.Completion completion : existing) {
            if (!completion.suggestion().isEmpty()) {
                if (brigSuggestions.stream().anyMatch(it -> it.getText().equals(completion.suggestion()))) {
                    continue;
                }
                candidates.add(toCandidate(completion));
            }
        }
    }
    
    private static Candidate toCandidate(final Suggestion suggestion, final ParseContext context) {
        Component tooltip = null;
        if (suggestion.getTooltip() != null) {
            tooltip = PaperAdventure.asAdventure(ComponentUtils.fromMessage(suggestion.getTooltip()));
        }
        return toCandidate(context.line.substring(context.suggestionStart, suggestion.getRange().getStart()) + suggestion.getText(), tooltip);
    }
    
    private static Candidate toCandidate(final AsyncTabCompleteEvent.Completion completion) {
        return toCandidate(completion.suggestion(), completion.tooltip());
    }
    
    private static Candidate toCandidate(final String suggestionText, final Component tooltip) {
        final String suggestionTooltip = PaperAdventure.ANSI_SERIALIZER.serializeOr(tooltip, null);
        return new PaperCandidate(suggestionText, suggestionText, null, suggestionTooltip, null, null, false);
    }
    
    private static AsyncTabCompleteEvent.Completion toCompletion(final Suggestion suggestion) {
        if (suggestion.getTooltip() == null) {
            return AsyncTabCompleteEvent.Completion.completion(suggestion.getText());
        }
        return AsyncTabCompleteEvent.Completion.completion(suggestion.getText(), PaperAdventure.asAdventure(ComponentUtils.fromMessage(suggestion.getTooltip())));
    }
    
    record ParseContext(String line, int suggestionStart) {}
    
    public static final class PaperCandidate extends Candidate
    {
        public PaperCandidate(final String value, final String display, final String group, final String descr, final String suffix, final String key, final boolean complete) {
            super(value, display, group, descr, suffix, key, complete);
        }
    }
}
