/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.console;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import com.google.common.base.Suppliers;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.dedicated.DedicatedServer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jline.reader.Candidate;
import org.jline.reader.LineReader;
import org.jline.reader.ParsedLine;

public final class BrigadierCommandCompleter {
    private final Supplier<CommandSourceStack> commandSourceStack;
    private final DedicatedServer server;
    private static transient /* synthetic */ String aYbtnWOHqT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BrigadierCommandCompleter(@NonNull DedicatedServer server) {
        this.server = server;
        this.commandSourceStack = Suppliers.memoize(this.server::createCommandSourceStack);
    }

    public void complete(@NonNull LineReader reader, @NonNull ParsedLine line, @NonNull List<Candidate> candidates, @NonNull List<AsyncTabCompleteEvent.Completion> existing) {
        if (this.server.overworld() == null) {
            return;
        }
        if (!GlobalConfiguration.get().console.enableBrigadierCompletions) {
            this.addCandidates(candidates, Collections.emptyList(), existing, new ParseContext(line.line(), 0));
            return;
        }
        CommandDispatcher<CommandSourceStack> dispatcher = this.server.getCommands().getDispatcher();
        ParseResults<CommandSourceStack> results = dispatcher.parse(new StringReader(line.line()), this.commandSourceStack.get());
        this.addCandidates(candidates, ((Suggestions)((CompletableFuture)CompletableFuture.supplyAsync(() -> dispatcher.getCompletionSuggestions(results, line.cursor()), this.server::scheduleOnMain).thenCompose(Function.identity())).join()).getList(), existing, new ParseContext(line.line(), results.getContext().findSuggestionContext((int)line.cursor()).startPos));
    }

    private void addCandidates(@NonNull List<Candidate> candidates, @NonNull List<Suggestion> brigSuggestions, @NonNull List<AsyncTabCompleteEvent.Completion> existing, @NonNull ParseContext context) {
        brigSuggestions.forEach(it -> {
            if (it.getText().isEmpty()) {
                return;
            }
            candidates.add(BrigadierCommandCompleter.toCandidate(it, context));
        });
        for (AsyncTabCompleteEvent.Completion completion : existing) {
            if (completion.suggestion().isEmpty() || brigSuggestions.stream().anyMatch(it -> it.getText().equals(completion.suggestion()))) continue;
            candidates.add(BrigadierCommandCompleter.toCandidate(completion));
        }
    }

    private static Candidate toCandidate(Suggestion suggestion, @NonNull ParseContext context) {
        Component tooltip = null;
        if (suggestion.getTooltip() != null) {
            tooltip = PaperAdventure.asAdventure(ComponentUtils.fromMessage(suggestion.getTooltip()));
        }
        return BrigadierCommandCompleter.toCandidate(context.line.substring(context.suggestionStart, suggestion.getRange().getStart()) + suggestion.getText(), tooltip);
    }

    private static @NonNull Candidate toCandidate( @NonNull AsyncTabCompleteEvent.Completion completion) {
        return BrigadierCommandCompleter.toCandidate(completion.suggestion(), completion.tooltip());
    }

    private static @NonNull Candidate toCandidate(@NonNull String suggestionText, @Nullable Component tooltip) {
        String suggestionTooltip = PaperAdventure.ANSI_SERIALIZER.serializeOr(tooltip, null);
        return new PaperCandidate(suggestionText, suggestionText, null, suggestionTooltip, null, null, false);
    }

    private static  @NonNull AsyncTabCompleteEvent.Completion toCompletion(@NonNull Suggestion suggestion) {
        if (suggestion.getTooltip() == null) {
            return AsyncTabCompleteEvent.Completion.completion(suggestion.getText());
        }
        return AsyncTabCompleteEvent.Completion.completion(suggestion.getText(), PaperAdventure.asAdventure(ComponentUtils.fromMessage(suggestion.getTooltip())));
    }

    private record ParseContext(String line, int suggestionStart) {
        private static transient /* synthetic */ String GxtKtVBTav = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public static final class PaperCandidate
    extends Candidate {
        private static transient /* synthetic */ String EkoeHEaCDH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PaperCandidate(String value, String display, String group, String descr, String suffix, String key, boolean complete) {
            super(value, display, group, descr, suffix, key, complete);
        }
    }
}

