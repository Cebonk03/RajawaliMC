// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.world.level.Level;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.commands.CommandSourceStack;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.arguments.ArgumentType;

public class DimensionArgument implements ArgumentType<Identifier>
{
    private static final Collection<String> EXAMPLES;
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE;
    
    @Override
    public Identifier parse(final StringReader reader) throws CommandSyntaxException {
        return Identifier.read(reader);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return (context.getSource() instanceof SharedSuggestionProvider) ? SharedSuggestionProvider.suggestResource(((SharedSuggestionProvider)context.getSource()).levels().stream().map((Function<? super Object, ? extends Identifier>)ResourceKey::identifier), builder) : Suggestions.empty();
    }
    
    @Override
    public Collection<String> getExamples() {
        return DimensionArgument.EXAMPLES;
    }
    
    public static DimensionArgument dimension() {
        return new DimensionArgument();
    }
    
    public static ServerLevel getDimension(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final Identifier identifier = context.getArgument(name, Identifier.class);
        final ResourceKey<Level> resourceKey = ResourceKey.create((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION, identifier);
        final ServerLevel level = context.getSource().getServer().getLevel(resourceKey);
        if (level == null) {
            throw DimensionArgument.ERROR_INVALID_VALUE.create(identifier);
        }
        return level;
    }
    
    static {
        EXAMPLES = Stream.of((ResourceKey[])new ResourceKey[] { Level.OVERWORLD, Level.NETHER }).map(key -> key.identifier().toString()).collect((Collector<? super Object, ?, Collection<String>>)Collectors.toList());
        ERROR_INVALID_VALUE = new DynamicCommandExceptionType(dimension -> Component.translatableEscape("argument.dimension.invalid", dimension));
    }
}
