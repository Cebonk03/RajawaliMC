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
import com.mojang.brigadier.StringReader;
import net.minecraft.world.phys.Vec3;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class Vec3Argument implements ArgumentType<Coordinates>
{
    private static final Collection<String> EXAMPLES;
    public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE;
    public static final SimpleCommandExceptionType ERROR_MIXED_TYPE;
    private final boolean centerCorrect;
    
    public Vec3Argument(final boolean centerCorrect) {
        this.centerCorrect = centerCorrect;
    }
    
    public static Vec3Argument vec3() {
        return new Vec3Argument(true);
    }
    
    public static Vec3Argument vec3(final boolean centerCorrect) {
        return new Vec3Argument(centerCorrect);
    }
    
    public static Vec3 getVec3(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Coordinates.class).getPosition(context.getSource());
    }
    
    public static Coordinates getCoordinates(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Coordinates.class);
    }
    
    @Override
    public Coordinates parse(final StringReader reader) throws CommandSyntaxException {
        return (reader.canRead() && reader.peek() == '^') ? LocalCoordinates.parse(reader) : WorldCoordinates.parseDouble(reader, this.centerCorrect);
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
            collection = ((SharedSuggestionProvider)context.getSource()).getAbsoluteCoordinates();
        }
        return SharedSuggestionProvider.suggestCoordinates(remaining, collection, builder, Commands.createValidator(this::parse));
    }
    
    @Override
    public Collection<String> getExamples() {
        return Vec3Argument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("0 0 0", "~ ~ ~", "^ ^ ^", "^1 ^ ^-5", "0.1 -0.5 .9", "~0.5 ~1 ~-5");
        ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.pos3d.incomplete"));
        ERROR_MIXED_TYPE = new SimpleCommandExceptionType(Component.translatable("argument.pos.mixed"));
    }
}
