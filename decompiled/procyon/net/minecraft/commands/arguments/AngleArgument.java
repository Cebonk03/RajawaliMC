// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.util.Mth;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.coordinates.WorldCoordinate;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class AngleArgument implements ArgumentType<SingleAngle>
{
    private static final Collection<String> EXAMPLES;
    public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE;
    public static final SimpleCommandExceptionType ERROR_INVALID_ANGLE;
    
    public static AngleArgument angle() {
        return new AngleArgument();
    }
    
    public static float getAngle(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, SingleAngle.class).getAngle(context.getSource());
    }
    
    @Override
    public SingleAngle parse(final StringReader reader) throws CommandSyntaxException {
        if (!reader.canRead()) {
            throw AngleArgument.ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        final boolean isRelative = WorldCoordinate.isRelative(reader);
        final float f = (reader.canRead() && reader.peek() != ' ') ? reader.readFloat() : 0.0f;
        if (!Float.isNaN(f) && !Float.isInfinite(f)) {
            return new SingleAngle(f, isRelative);
        }
        throw AngleArgument.ERROR_INVALID_ANGLE.createWithContext(reader);
    }
    
    @Override
    public Collection<String> getExamples() {
        return AngleArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("0", "~", "~-5");
        ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.angle.incomplete"));
        ERROR_INVALID_ANGLE = new SimpleCommandExceptionType(Component.translatable("argument.angle.invalid"));
    }
    
    public static final class SingleAngle
    {
        private final float angle;
        private final boolean isRelative;
        
        SingleAngle(final float angle, final boolean isRelative) {
            this.angle = angle;
            this.isRelative = isRelative;
        }
        
        public float getAngle(final CommandSourceStack source) {
            return Mth.wrapDegrees(this.isRelative ? (this.angle + source.getRotation().y) : this.angle);
        }
    }
}
