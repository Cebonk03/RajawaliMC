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
import com.mojang.brigadier.StringReader;
import net.minecraft.world.level.Level;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class BlockPosArgument implements ArgumentType<Coordinates>
{
    private static final Collection<String> EXAMPLES;
    public static final SimpleCommandExceptionType ERROR_NOT_LOADED;
    public static final SimpleCommandExceptionType ERROR_OUT_OF_WORLD;
    public static final SimpleCommandExceptionType ERROR_OUT_OF_BOUNDS;
    
    public static BlockPosArgument blockPos() {
        return new BlockPosArgument();
    }
    
    public static BlockPos getLoadedBlockPos(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final ServerLevel level = context.getSource().getLevel();
        return getLoadedBlockPos(context, level, name);
    }
    
    public static BlockPos getLoadedBlockPos(final CommandContext<CommandSourceStack> context, final ServerLevel level, final String name) throws CommandSyntaxException {
        final BlockPos blockPos = getBlockPos(context, name);
        if (!level.hasChunkAt(blockPos)) {
            throw BlockPosArgument.ERROR_NOT_LOADED.create();
        }
        if (!level.isInWorldBounds(blockPos)) {
            throw BlockPosArgument.ERROR_OUT_OF_WORLD.create();
        }
        return blockPos;
    }
    
    public static BlockPos getBlockPos(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Coordinates.class).getBlockPos(context.getSource());
    }
    
    public static BlockPos getSpawnablePos(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final BlockPos blockPos = getBlockPos(context, name);
        if (!Level.isInSpawnableBounds(blockPos)) {
            throw BlockPosArgument.ERROR_OUT_OF_BOUNDS.create();
        }
        return blockPos;
    }
    
    @Override
    public Coordinates parse(final StringReader reader) throws CommandSyntaxException {
        return (reader.canRead() && reader.peek() == '^') ? LocalCoordinates.parse(reader) : WorldCoordinates.parseInt(reader);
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
        return SharedSuggestionProvider.suggestCoordinates(remaining, collection, builder, Commands.createValidator(this::parse));
    }
    
    @Override
    public Collection<String> getExamples() {
        return BlockPosArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("0 0 0", "~ ~ ~", "^ ^ ^", "^1 ^ ^-5", "~0.5 ~1 ~-5");
        ERROR_NOT_LOADED = new SimpleCommandExceptionType(Component.translatable("argument.pos.unloaded"));
        ERROR_OUT_OF_WORLD = new SimpleCommandExceptionType(Component.translatable("argument.pos.outofworld"));
        ERROR_OUT_OF_BOUNDS = new SimpleCommandExceptionType(Component.translatable("argument.pos.outofbounds"));
    }
}
