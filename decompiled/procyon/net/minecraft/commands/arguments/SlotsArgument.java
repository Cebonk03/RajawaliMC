// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.List;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.world.inventory.SlotRanges;
import net.minecraft.commands.ParserUtils;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.world.inventory.SlotRange;
import com.mojang.brigadier.arguments.ArgumentType;

public class SlotsArgument implements ArgumentType<SlotRange>
{
    private static final Collection<String> EXAMPLES;
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_SLOT;
    
    public static SlotsArgument slots() {
        return new SlotsArgument();
    }
    
    public static SlotRange getSlots(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, SlotRange.class);
    }
    
    @Override
    public SlotRange parse(final StringReader reader) throws CommandSyntaxException {
        final String _while = ParserUtils.readWhile(reader, value -> value != ' ');
        final SlotRange slotRange = SlotRanges.nameToIds(_while);
        if (slotRange == null) {
            throw SlotsArgument.ERROR_UNKNOWN_SLOT.createWithContext(reader, _while);
        }
        return slotRange;
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder suggestionBuilder) {
        return SharedSuggestionProvider.suggest(SlotRanges.allNames(), suggestionBuilder);
    }
    
    @Override
    public Collection<String> getExamples() {
        return SlotsArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = List.of("container.*", "container.5", "weapon");
        ERROR_UNKNOWN_SLOT = new DynamicCommandExceptionType(object -> Component.translatableEscape("slot.unknown", object));
    }
}
