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
import net.minecraft.core.Direction;
import java.util.EnumSet;
import com.mojang.brigadier.arguments.ArgumentType;

public class SwizzleArgument implements ArgumentType<EnumSet<Direction.Axis>>
{
    private static final Collection<String> EXAMPLES;
    private static final SimpleCommandExceptionType ERROR_INVALID;
    
    public static SwizzleArgument swizzle() {
        return new SwizzleArgument();
    }
    
    public static EnumSet<Direction.Axis> getSwizzle(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, EnumSet.class);
    }
    
    @Override
    public EnumSet<Direction.Axis> parse(final StringReader reader) throws CommandSyntaxException {
        final EnumSet<Direction.Axis> set = EnumSet.noneOf(Direction.Axis.class);
        while (reader.canRead() && reader.peek() != ' ') {
            final char c = reader.read();
            final Direction.Axis axis = switch (c) {
                case 'x' -> Direction.Axis.X;
                case 'y' -> Direction.Axis.Y;
                case 'z' -> Direction.Axis.Z;
                default -> throw SwizzleArgument.ERROR_INVALID.createWithContext(reader);
            };
            if (set.contains(axis)) {
                throw SwizzleArgument.ERROR_INVALID.createWithContext(reader);
            }
            set.add(axis);
        }
        return set;
    }
    
    @Override
    public Collection<String> getExamples() {
        return SwizzleArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("xyz", "x");
        ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("arguments.swizzle.invalid"));
    }
}
