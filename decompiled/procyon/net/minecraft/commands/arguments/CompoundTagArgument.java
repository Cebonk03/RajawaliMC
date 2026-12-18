// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.Arrays;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.TagParser;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import net.minecraft.nbt.CompoundTag;
import com.mojang.brigadier.arguments.ArgumentType;

public class CompoundTagArgument implements ArgumentType<CompoundTag>
{
    private static final Collection<String> EXAMPLES;
    
    private CompoundTagArgument() {
    }
    
    public static CompoundTagArgument compoundTag() {
        return new CompoundTagArgument();
    }
    
    public static <S> CompoundTag getCompoundTag(final CommandContext<S> context, final String name) {
        return context.getArgument(name, CompoundTag.class);
    }
    
    @Override
    public CompoundTag parse(final StringReader reader) throws CommandSyntaxException {
        return TagParser.parseCompoundAsArgument(reader);
    }
    
    @Override
    public Collection<String> getExamples() {
        return CompoundTagArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("{}", "{foo=bar}");
    }
}
