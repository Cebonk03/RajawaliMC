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
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.ChatFormatting;
import com.mojang.brigadier.arguments.ArgumentType;

public class ColorArgument implements ArgumentType<ChatFormatting>
{
    private static final Collection<String> EXAMPLES;
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE;
    
    private ColorArgument() {
    }
    
    public static ColorArgument color() {
        return new ColorArgument();
    }
    
    public static ChatFormatting getColor(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, ChatFormatting.class);
    }
    
    @Override
    public ChatFormatting parse(final StringReader reader) throws CommandSyntaxException {
        final String unquotedString = reader.readUnquotedString();
        final ChatFormatting byName = ChatFormatting.getByName(unquotedString);
        if (byName != null && !byName.isFormat()) {
            return byName;
        }
        throw ColorArgument.ERROR_INVALID_VALUE.createWithContext(reader, unquotedString);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(ChatFormatting.getNames(true, false), builder);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ColorArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("red", "green");
        ERROR_INVALID_VALUE = new DynamicCommandExceptionType(color -> Component.translatableEscape("argument.color.invalid", color));
    }
}
