// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import java.util.function.Function;
import java.util.Arrays;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.world.scores.DisplaySlot;
import com.mojang.brigadier.arguments.ArgumentType;

public class ScoreboardSlotArgument implements ArgumentType<DisplaySlot>
{
    private static final Collection<String> EXAMPLES;
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE;
    
    private ScoreboardSlotArgument() {
    }
    
    public static ScoreboardSlotArgument displaySlot() {
        return new ScoreboardSlotArgument();
    }
    
    public static DisplaySlot getDisplaySlot(final CommandContext<CommandSourceStack> context, final String slot) {
        return context.getArgument(slot, DisplaySlot.class);
    }
    
    @Override
    public DisplaySlot parse(final StringReader reader) throws CommandSyntaxException {
        final String unquotedString = reader.readUnquotedString();
        final DisplaySlot displaySlot = DisplaySlot.CODEC.byName(unquotedString);
        if (displaySlot == null) {
            throw ScoreboardSlotArgument.ERROR_INVALID_VALUE.createWithContext(reader, unquotedString);
        }
        return displaySlot;
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(Arrays.stream(DisplaySlot.values()).map((Function<? super DisplaySlot, ? extends String>)DisplaySlot::getSerializedName), builder);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ScoreboardSlotArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("sidebar", "foo.bar");
        ERROR_INVALID_VALUE = new DynamicCommandExceptionType(displaySlot -> Component.translatableEscape("argument.scoreboardDisplaySlot.invalid", displaySlot));
    }
}
