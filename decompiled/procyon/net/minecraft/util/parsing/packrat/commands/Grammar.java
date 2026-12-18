// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import java.util.function.Consumer;
import net.minecraft.util.parsing.packrat.SuggestionSupplier;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.util.parsing.packrat.ErrorEntry;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;
import net.minecraft.util.parsing.packrat.ErrorCollector;
import java.util.Optional;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.NamedRule;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Dictionary;

record Grammar<T>(Dictionary<StringReader> rules, NamedRule<StringReader, T> top) implements CommandArgumentParser<T> {
    public Grammar {
        rules.checkAllBound();
    }
    
    public Optional<T> parse(final ParseState<StringReader> parseState) {
        return parseState.parseTopRule(this.top);
    }
    
    @Override
    public T parseForCommands(final StringReader reader) throws CommandSyntaxException {
        final ErrorCollector.LongestOnly<StringReader> longestOnly = new ErrorCollector.LongestOnly<StringReader>();
        final StringReaderParserState stringReaderParserState = new StringReaderParserState(longestOnly, reader);
        final Optional<T> optional = this.parse(stringReaderParserState);
        if (optional.isPresent()) {
            return optional.get();
        }
        final List<ErrorEntry<StringReader>> list = longestOnly.entries();
        final List<Exception> list2 = list.stream().mapMulti((errorEntry, consumer) -> {
            final Object patt0$temp = errorEntry.reason();
            if (patt0$temp instanceof DelayedException) {
                final DelayedException<?> delayedException = (DelayedException<?>)patt0$temp;
                consumer.accept(delayedException.create(reader.getString(), errorEntry.cursor()));
            }
            else {
                final Object patt1$temp = errorEntry.reason();
                if (patt1$temp instanceof final Exception exception2) {
                    consumer.accept(exception2);
                }
            }
            return;
        }).toList();
        for (final Exception exception : list2) {
            if (exception instanceof final CommandSyntaxException commandSyntaxException) {
                throw commandSyntaxException;
            }
        }
        if (list2.size() == 1) {
            final RuntimeException value = list2.get(0);
            if (value instanceof RuntimeException) {
                final RuntimeException runtimeException = value;
                throw runtimeException;
            }
        }
        throw new IllegalStateException("Failed to parse: " + (String)list.stream().map((Function<? super Object, ?>)ErrorEntry::toString).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
    }
    
    @Override
    public CompletableFuture<Suggestions> parseForSuggestions(final SuggestionsBuilder builder) {
        final StringReader stringReader = new StringReader(builder.getInput());
        stringReader.setCursor(builder.getStart());
        final ErrorCollector.LongestOnly<StringReader> longestOnly = new ErrorCollector.LongestOnly<StringReader>();
        final StringReaderParserState stringReaderParserState = new StringReaderParserState(longestOnly, stringReader);
        this.parse(stringReaderParserState);
        final List<ErrorEntry<StringReader>> list = longestOnly.entries();
        if (list.isEmpty()) {
            return builder.buildFuture();
        }
        final SuggestionsBuilder suggestionsBuilder = builder.createOffset(longestOnly.cursor());
        for (final ErrorEntry<StringReader> errorEntry : list) {
            final SuggestionSupplier<StringReader> suggestions = errorEntry.suggestions();
            if (suggestions instanceof final ResourceSuggestion resourceSuggestion) {
                SharedSuggestionProvider.suggestResource(resourceSuggestion.possibleResources(), suggestionsBuilder);
            }
            else {
                SharedSuggestionProvider.suggest(errorEntry.suggestions().possibleValues(stringReaderParserState), suggestionsBuilder);
            }
        }
        return suggestionsBuilder.buildFuture();
    }
}
