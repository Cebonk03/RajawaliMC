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
import net.minecraft.world.inventory.SlotRange;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.world.inventory.SlotRanges;
import net.minecraft.commands.ParserUtils;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class SlotArgument implements ArgumentType<Integer>
{
    private static final Collection<String> EXAMPLES;
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_SLOT;
    private static final DynamicCommandExceptionType ERROR_ONLY_SINGLE_SLOT_ALLOWED;
    
    public static SlotArgument slot() {
        return new SlotArgument();
    }
    
    public static int getSlot(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Integer.class);
    }
    
    @Override
    public Integer parse(final StringReader reader) throws CommandSyntaxException {
        final String _while = ParserUtils.readWhile(reader, value -> value != ' ');
        final SlotRange slotRange = SlotRanges.nameToIds(_while);
        if (slotRange == null) {
            throw SlotArgument.ERROR_UNKNOWN_SLOT.createWithContext(reader, _while);
        }
        if (slotRange.size() != 1) {
            throw SlotArgument.ERROR_ONLY_SINGLE_SLOT_ALLOWED.createWithContext(reader, _while);
        }
        return slotRange.slots().getInt(0);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(SlotRanges.singleSlotNames(), builder);
    }
    
    @Override
    public Collection<String> getExamples() {
        return SlotArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("container.5", "weapon");
        ERROR_UNKNOWN_SLOT = new DynamicCommandExceptionType(slot -> Component.translatableEscape("slot.unknown", slot));
        ERROR_ONLY_SINGLE_SLOT_ALLOWED = new DynamicCommandExceptionType(object -> Component.translatableEscape("slot.only_single_allowed", object));
    }
}
