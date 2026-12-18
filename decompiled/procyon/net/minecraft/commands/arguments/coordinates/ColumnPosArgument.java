// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import net.minecraft.commands.Commands;
import java.util.Collections;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class ColumnPosArgument implements ArgumentType<Coordinates>
{
    private static final Collection<String> EXAMPLES;
    public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE;
    
    public static ColumnPosArgument columnPos() {
        return new ColumnPosArgument();
    }
    
    public static ColumnPos getColumnPos(final CommandContext<CommandSourceStack> context, final String name) {
        final BlockPos blockPos = context.getArgument(name, Coordinates.class).getBlockPos(context.getSource());
        return new ColumnPos(blockPos.getX(), blockPos.getZ());
    }
    
    @Override
    public Coordinates parse(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        if (!reader.canRead()) {
            throw ColumnPosArgument.ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        final WorldCoordinate worldCoordinate = WorldCoordinate.parseInt(reader);
        if (reader.canRead() && reader.peek() == ' ') {
            reader.skip();
            final WorldCoordinate worldCoordinate2 = WorldCoordinate.parseInt(reader);
            return new WorldCoordinates(worldCoordinate, new WorldCoordinate(true, 0.0), worldCoordinate2);
        }
        reader.setCursor(cursor);
        throw ColumnPosArgument.ERROR_NOT_COMPLETE.createWithContext(reader);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        if (!(context.getSource() instanceof SharedSuggestionProvider)) {
            return Suggestions.empty();
        }
        final String remaining = builder.getRemaining();
        Collection<SharedSuggestionProvider.TextCoordinates> collection;
        if (!remaining.isEmpty() && remaining.charAt(0) == '^') {
            collection = Collections.singleton(SharedSuggestionProvider.TextCoordinates.DEFAULT_LOCAL);
        }
        else {
            collection = ((SharedSuggestionProvider)context.getSource()).getRelevantCoordinates();
        }
        return SharedSuggestionProvider.suggest2DCoordinates(remaining, collection, builder, Commands.createValidator(this::parse));
    }
    
    @Override
    public Collection<String> getExamples() {
        return ColumnPosArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("0 0", "~ ~", "~1 ~-2", "^ ^", "^-1 ^0");
        ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.pos2d.incomplete"));
    }
}
