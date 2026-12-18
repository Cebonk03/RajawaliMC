// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class RotationArgument implements ArgumentType<Coordinates>
{
    private static final Collection<String> EXAMPLES;
    public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE;
    
    public static RotationArgument rotation() {
        return new RotationArgument();
    }
    
    public static Coordinates getRotation(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Coordinates.class);
    }
    
    @Override
    public Coordinates parse(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        if (!reader.canRead()) {
            throw RotationArgument.ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        final WorldCoordinate worldCoordinate = WorldCoordinate.parseDouble(reader, false);
        if (reader.canRead() && reader.peek() == ' ') {
            reader.skip();
            final WorldCoordinate worldCoordinate2 = WorldCoordinate.parseDouble(reader, false);
            return new WorldCoordinates(worldCoordinate2, worldCoordinate, new WorldCoordinate(true, 0.0));
        }
        reader.setCursor(cursor);
        throw RotationArgument.ERROR_NOT_COMPLETE.createWithContext(reader);
    }
    
    @Override
    public Collection<String> getExamples() {
        return RotationArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("0 0", "~ ~", "~-5 ~5");
        ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.rotation.incomplete"));
    }
}
