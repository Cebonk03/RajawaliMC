// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.util.Mth;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class OperationArgument implements ArgumentType<Operation>
{
    private static final Collection<String> EXAMPLES;
    private static final SimpleCommandExceptionType ERROR_INVALID_OPERATION;
    private static final SimpleCommandExceptionType ERROR_DIVIDE_BY_ZERO;
    
    public static OperationArgument operation() {
        return new OperationArgument();
    }
    
    public static Operation getOperation(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Operation.class);
    }
    
    @Override
    public Operation parse(final StringReader reader) throws CommandSyntaxException {
        if (!reader.canRead()) {
            throw OperationArgument.ERROR_INVALID_OPERATION.createWithContext(reader);
        }
        final int cursor = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') {
            reader.skip();
        }
        return getOperation(reader.getString().substring(cursor, reader.getCursor()));
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(new String[] { "=", "+=", "-=", "*=", "/=", "%=", "<", ">", "><" }, builder);
    }
    
    @Override
    public Collection<String> getExamples() {
        return OperationArgument.EXAMPLES;
    }
    
    private static Operation getOperation(final String name) throws CommandSyntaxException {
        return name.equals("><") ? ((targetScore, sourceScore) -> {
            final int i = targetScore.get();
            targetScore.set(sourceScore.get());
            sourceScore.set(i);
        }) : getSimpleOperation(name);
    }
    
    private static SimpleOperation getSimpleOperation(final String name) throws CommandSyntaxException {
        return switch (name) {
            case "=" -> (targetScore, sourceScore) -> sourceScore;
            case "+=" -> Integer::sum;
            case "-=" -> (targetScore, sourceScore) -> targetScore - sourceScore;
            case "*=" -> (targetScore, sourceScore) -> targetScore * sourceScore;
            case "/=" -> (targetScore, sourceScore) -> {
                if (sourceScore == 0) {
                    throw OperationArgument.ERROR_DIVIDE_BY_ZERO.create();
                }
                else {
                    return Mth.floorDiv(targetScore, sourceScore);
                }
            };
            case "%=" -> (targetScore, sourceScore) -> {
                if (sourceScore == 0) {
                    throw OperationArgument.ERROR_DIVIDE_BY_ZERO.create();
                }
                else {
                    return Mth.positiveModulo(targetScore, sourceScore);
                }
            };
            case "<" -> Math::min;
            case ">" -> Math::max;
            default -> throw OperationArgument.ERROR_INVALID_OPERATION.create();
        };
    }
    
    static {
        EXAMPLES = Arrays.asList("=", ">", "<");
        ERROR_INVALID_OPERATION = new SimpleCommandExceptionType(Component.translatable("arguments.operation.invalid"));
        ERROR_DIVIDE_BY_ZERO = new SimpleCommandExceptionType(Component.translatable("arguments.operation.div0"));
    }
    
    @FunctionalInterface
    interface SimpleOperation extends Operation
    {
        int apply(final int p0, final int p1) throws CommandSyntaxException;
        
        default void apply(final ScoreAccess targetScore, final ScoreAccess sourceScore) throws CommandSyntaxException {
            targetScore.set(this.apply(targetScore.get(), sourceScore.get()));
        }
    }
    
    @FunctionalInterface
    public interface Operation
    {
        void apply(final ScoreAccess p0, final ScoreAccess p1) throws CommandSyntaxException;
    }
}
