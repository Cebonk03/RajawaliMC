// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.item;

import java.util.Arrays;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import net.minecraft.core.HolderLookup;
import net.minecraft.commands.CommandBuildContext;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class ItemArgument implements ArgumentType<ItemInput>
{
    private static final Collection<String> EXAMPLES;
    private final ItemParser parser;
    
    public ItemArgument(final CommandBuildContext context) {
        this.parser = new ItemParser(context);
    }
    
    public static ItemArgument item(final CommandBuildContext context) {
        return new ItemArgument(context);
    }
    
    @Override
    public ItemInput parse(final StringReader reader) throws CommandSyntaxException {
        final ItemParser.ItemResult itemResult = this.parser.parse(reader);
        return new ItemInput(itemResult.item(), itemResult.components());
    }
    
    public static <S> ItemInput getItem(final CommandContext<S> context, final String name) {
        return context.getArgument(name, ItemInput.class);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return this.parser.fillSuggestions(builder);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ItemArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("stick", "minecraft:stick", "stick{foo=bar}");
    }
}
