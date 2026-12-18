// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import com.mojang.serialization.DataResult;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import java.util.function.Function;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;

public interface CommandArgumentParser<T>
{
    T parseForCommands(final StringReader p0) throws CommandSyntaxException;
    
    CompletableFuture<Suggestions> parseForSuggestions(final SuggestionsBuilder p0);
    
    default <S> CommandArgumentParser<S> mapResult(final Function<T, S> mapper) {
        return new CommandArgumentParser<S>() {
            @Override
            public S parseForCommands(final StringReader reader) throws CommandSyntaxException {
                return mapper.apply(CommandArgumentParser.this.parseForCommands(reader));
            }
            
            @Override
            public CompletableFuture<Suggestions> parseForSuggestions(final SuggestionsBuilder builder) {
                return CommandArgumentParser.this.parseForSuggestions(builder);
            }
        };
    }
    
    default <T, O> CommandArgumentParser<T> withCodec(final DynamicOps<O> ops, final CommandArgumentParser<O> parser, final Codec<T> codec, final DynamicCommandExceptionType error) {
        return new CommandArgumentParser<T>() {
            @Override
            public T parseForCommands(final StringReader reader) throws CommandSyntaxException {
                final int cursor = reader.getCursor();
                final O object = parser.parseForCommands(reader);
                final DataResult<T> dataResult = codec.parse(ops, object);
                return dataResult.getOrThrow(string -> {
                    final Object val$error = error;
                    reader.setCursor(cursor);
                    return error.createWithContext(reader, string);
                });
            }
            
            @Override
            public CompletableFuture<Suggestions> parseForSuggestions(final SuggestionsBuilder builder) {
                return CommandArgumentParser.this.parseForSuggestions(builder);
            }
        };
    }
}
