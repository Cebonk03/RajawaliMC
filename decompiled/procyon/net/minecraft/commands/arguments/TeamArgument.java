// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class TeamArgument implements ArgumentType<String>
{
    private static final Collection<String> EXAMPLES;
    private static final DynamicCommandExceptionType ERROR_TEAM_NOT_FOUND;
    
    public static TeamArgument team() {
        return new TeamArgument();
    }
    
    public static PlayerTeam getTeam(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final String string = context.getArgument(name, String.class);
        final Scoreboard scoreboard = context.getSource().getServer().getScoreboard();
        final PlayerTeam playerTeam = scoreboard.getPlayerTeam(string);
        if (playerTeam == null) {
            throw TeamArgument.ERROR_TEAM_NOT_FOUND.create(string);
        }
        return playerTeam;
    }
    
    @Override
    public String parse(final StringReader reader) throws CommandSyntaxException {
        return reader.readUnquotedString();
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return (context.getSource() instanceof SharedSuggestionProvider) ? SharedSuggestionProvider.suggest(((SharedSuggestionProvider)context.getSource()).getAllTeams(), builder) : Suggestions.empty();
    }
    
    @Override
    public Collection<String> getExamples() {
        return TeamArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "123");
        ERROR_TEAM_NOT_FOUND = new DynamicCommandExceptionType(team -> Component.translatableEscape("team.notFound", team));
    }
}
