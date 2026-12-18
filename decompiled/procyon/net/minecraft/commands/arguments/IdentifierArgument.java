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
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.arguments.ArgumentType;

public class IdentifierArgument implements ArgumentType<Identifier>
{
    private static final Collection<String> EXAMPLES;
    
    public static IdentifierArgument id() {
        return new IdentifierArgument();
    }
    
    public static Identifier getId(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Identifier.class);
    }
    
    @Override
    public Identifier parse(final StringReader reader) throws CommandSyntaxException {
        return Identifier.read(reader);
    }
    
    @Override
    public Collection<String> getExamples() {
        return IdentifierArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "foo:bar", "012");
    }
}
