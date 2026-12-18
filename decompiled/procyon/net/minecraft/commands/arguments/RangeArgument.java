// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.Arrays;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.advancements.criterion.MinMaxBounds;

public interface RangeArgument<T extends MinMaxBounds<?>> extends ArgumentType<T>
{
    default Ints intRange() {
        return new Ints();
    }
    
    default Floats floatRange() {
        return new Floats();
    }
    
    public static class Floats implements RangeArgument<MinMaxBounds.Doubles>
    {
        private static final Collection<String> EXAMPLES;
        
        public static MinMaxBounds.Doubles getRange(final CommandContext<CommandSourceStack> context, final String name) {
            return context.getArgument(name, MinMaxBounds.Doubles.class);
        }
        
        @Override
        public MinMaxBounds.Doubles parse(final StringReader reader) throws CommandSyntaxException {
            return MinMaxBounds.Doubles.fromReader(reader);
        }
        
        @Override
        public Collection<String> getExamples() {
            return Floats.EXAMPLES;
        }
        
        static {
            EXAMPLES = Arrays.asList("0..5.2", "0", "-5.4", "-100.76..", "..100");
        }
    }
    
    public static class Ints implements RangeArgument<MinMaxBounds.Ints>
    {
        private static final Collection<String> EXAMPLES;
        
        public static MinMaxBounds.Ints getRange(final CommandContext<CommandSourceStack> context, final String name) {
            return context.getArgument(name, MinMaxBounds.Ints.class);
        }
        
        @Override
        public MinMaxBounds.Ints parse(final StringReader reader) throws CommandSyntaxException {
            return MinMaxBounds.Ints.fromReader(reader);
        }
        
        @Override
        public Collection<String> getExamples() {
            return Ints.EXAMPLES;
        }
        
        static {
            EXAMPLES = Arrays.asList("0..5", "0", "-5", "-100..", "..100");
        }
    }
}
