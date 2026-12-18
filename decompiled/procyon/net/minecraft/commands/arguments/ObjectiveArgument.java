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
import net.minecraft.world.scores.Objective;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class ObjectiveArgument implements ArgumentType<String>
{
    private static final Collection<String> EXAMPLES;
    private static final DynamicCommandExceptionType ERROR_OBJECTIVE_NOT_FOUND;
    private static final DynamicCommandExceptionType ERROR_OBJECTIVE_READ_ONLY;
    
    public static ObjectiveArgument objective() {
        return new ObjectiveArgument();
    }
    
    public static Objective getObjective(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final String string = context.getArgument(name, String.class);
        final Scoreboard scoreboard = context.getSource().getServer().getScoreboard();
        final Objective objective = scoreboard.getObjective(string);
        if (objective == null) {
            throw ObjectiveArgument.ERROR_OBJECTIVE_NOT_FOUND.create(string);
        }
        return objective;
    }
    
    public static Objective getWritableObjective(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final Objective objective = getObjective(context, name);
        if (objective.getCriteria().isReadOnly()) {
            throw ObjectiveArgument.ERROR_OBJECTIVE_READ_ONLY.create(objective.getName());
        }
        return objective;
    }
    
    @Override
    public String parse(final StringReader reader) throws CommandSyntaxException {
        return reader.readUnquotedString();
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        final S source = context.getSource();
        if (source instanceof final CommandSourceStack commandSourceStack) {
            return SharedSuggestionProvider.suggest(commandSourceStack.getServer().getScoreboard().getObjectiveNames(), builder);
        }
        CompletableFuture<Suggestions> completableFuture;
        if (source instanceof final SharedSuggestionProvider sharedSuggestionProvider) {
            completableFuture = sharedSuggestionProvider.customSuggestion(context);
        }
        else {
            completableFuture = Suggestions.empty();
        }
        return completableFuture;
    }
    
    @Override
    public Collection<String> getExamples() {
        return ObjectiveArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "*", "012");
        ERROR_OBJECTIVE_NOT_FOUND = new DynamicCommandExceptionType(objective -> Component.translatableEscape("arguments.objective.notFound", objective));
        ERROR_OBJECTIVE_READ_ONLY = new DynamicCommandExceptionType(objective -> Component.translatableEscape("arguments.objective.readonly", objective));
    }
}
