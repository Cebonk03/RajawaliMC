// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.CommandSourceStack;
import java.util.function.Function;
import java.util.Arrays;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.world.level.GameType;
import com.mojang.brigadier.arguments.ArgumentType;

public class GameModeArgument implements ArgumentType<GameType>
{
    private static final Collection<String> EXAMPLES;
    private static final GameType[] VALUES;
    private static final DynamicCommandExceptionType ERROR_INVALID;
    
    @Override
    public GameType parse(final StringReader reader) throws CommandSyntaxException {
        final String unquotedString = reader.readUnquotedString();
        final GameType gameType = GameType.byName(unquotedString, null);
        if (gameType == null) {
            throw GameModeArgument.ERROR_INVALID.createWithContext(reader, unquotedString);
        }
        return gameType;
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return (context.getSource() instanceof SharedSuggestionProvider) ? SharedSuggestionProvider.suggest(Arrays.stream(GameModeArgument.VALUES).map((Function<? super GameType, ? extends String>)GameType::getName), builder) : Suggestions.empty();
    }
    
    @Override
    public Collection<String> getExamples() {
        return GameModeArgument.EXAMPLES;
    }
    
    public static GameModeArgument gameMode() {
        return new GameModeArgument();
    }
    
    public static GameType getGameMode(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, GameType.class);
    }
    
    static {
        EXAMPLES = Stream.of(new GameType[] { GameType.SURVIVAL, GameType.CREATIVE }).map((Function<? super GameType, ?>)GameType::getName).collect((Collector<? super Object, ?, Collection<String>>)Collectors.toList());
        VALUES = GameType.values();
        ERROR_INVALID = new DynamicCommandExceptionType(invalidGameType -> Component.translatableEscape("argument.gamemode.invalid", invalidGameType));
    }
}
