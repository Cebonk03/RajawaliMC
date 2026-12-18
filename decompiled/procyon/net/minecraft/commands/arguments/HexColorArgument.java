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
import net.minecraft.util.ARGB;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class HexColorArgument implements ArgumentType<Integer>
{
    private static final Collection<String> EXAMPLES;
    public static final DynamicCommandExceptionType ERROR_INVALID_HEX;
    
    private HexColorArgument() {
    }
    
    public static HexColorArgument hexColor() {
        return new HexColorArgument();
    }
    
    public static Integer getHexColor(final CommandContext<CommandSourceStack> context, final String argument) {
        return context.getArgument(argument, Integer.class);
    }
    
    @Override
    public Integer parse(final StringReader reader) throws CommandSyntaxException {
        final String unquotedString = reader.readUnquotedString();
        return switch (unquotedString.length()) {
            case 3 -> ARGB.color(duplicateDigit(Integer.parseInt(unquotedString, 0, 1, 16)), duplicateDigit(Integer.parseInt(unquotedString, 1, 2, 16)), duplicateDigit(Integer.parseInt(unquotedString, 2, 3, 16)));
            case 6 -> ARGB.color(Integer.parseInt(unquotedString, 0, 2, 16), Integer.parseInt(unquotedString, 2, 4, 16), Integer.parseInt(unquotedString, 4, 6, 16));
            default -> throw HexColorArgument.ERROR_INVALID_HEX.createWithContext(reader, unquotedString);
        };
    }
    
    private static int duplicateDigit(final int digit) {
        return digit * 17;
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(HexColorArgument.EXAMPLES, builder);
    }
    
    @Override
    public Collection<String> getExamples() {
        return HexColorArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("F00", "FF0000");
        ERROR_INVALID_HEX = new DynamicCommandExceptionType(object -> Component.translatableEscape("argument.hexcolor.invalid", object));
    }
}
