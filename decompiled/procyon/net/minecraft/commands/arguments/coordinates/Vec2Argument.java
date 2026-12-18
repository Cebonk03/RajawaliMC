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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.Vec2;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class Vec2Argument implements ArgumentType<Coordinates>
{
    private static final Collection<String> EXAMPLES;
    public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE;
    private final boolean centerCorrect;
    
    public Vec2Argument(final boolean centerCorrect) {
        this.centerCorrect = centerCorrect;
    }
    
    public static Vec2Argument vec2() {
        return new Vec2Argument(true);
    }
    
    public static Vec2Argument vec2(final boolean centerCorrect) {
        return new Vec2Argument(centerCorrect);
    }
    
    public static Vec2 getVec2(final CommandContext<CommandSourceStack> context, final String name) {
        final Vec3 position = context.getArgument(name, Coordinates.class).getPosition(context.getSource());
        return new Vec2((float)position.x, (float)position.z);
    }
    
    @Override
    public Coordinates parse(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        if (!reader.canRead()) {
            throw Vec2Argument.ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        final WorldCoordinate worldCoordinate = WorldCoordinate.parseDouble(reader, this.centerCorrect);
        if (reader.canRead() && reader.peek() == ' ') {
            reader.skip();
            final WorldCoordinate worldCoordinate2 = WorldCoordinate.parseDouble(reader, this.centerCorrect);
            return new WorldCoordinates(worldCoordinate, new WorldCoordinate(true, 0.0), worldCoordinate2);
        }
        reader.setCursor(cursor);
        throw Vec2Argument.ERROR_NOT_COMPLETE.createWithContext(reader);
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
        return SharedSuggestionProvider.suggest2DCoordinates(remaining, collection, builder, Commands.createValidator(this::parse));
    }
    
    @Override
    public Collection<String> getExamples() {
        return Vec2Argument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("0 0", "~ ~", "0.1 -0.5", "~1 ~-2");
        ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.pos2d.incomplete"));
    }
}
