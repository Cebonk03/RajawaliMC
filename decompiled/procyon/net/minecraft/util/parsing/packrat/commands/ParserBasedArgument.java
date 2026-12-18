// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;

public abstract class ParserBasedArgument<T> implements ArgumentType<T>
{
    private final CommandArgumentParser<T> parser;
    
    public ParserBasedArgument(final CommandArgumentParser<T> parser) {
        this.parser = parser;
    }
    
    @Override
    public T parse(final StringReader reader) throws CommandSyntaxException {
        return this.parser.parseForCommands(reader);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder suggestionsBuilder) {
        return this.parser.parseForSuggestions(suggestionsBuilder);
    }
}
