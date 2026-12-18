// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.SnbtGrammar;
import net.minecraft.nbt.NbtOps;
import java.util.Arrays;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.util.parsing.packrat.commands.CommandArgumentParser;
import java.util.Collection;
import net.minecraft.nbt.Tag;
import net.minecraft.util.parsing.packrat.commands.ParserBasedArgument;

public class NbtTagArgument extends ParserBasedArgument<Tag>
{
    private static final Collection<String> EXAMPLES;
    private static final CommandArgumentParser<Tag> TAG_PARSER;
    
    private NbtTagArgument() {
        super(NbtTagArgument.TAG_PARSER);
    }
    
    public static NbtTagArgument nbtTag() {
        return new NbtTagArgument();
    }
    
    public static <S> Tag getNbtTag(final CommandContext<S> context, final String name) {
        return context.getArgument(name, Tag.class);
    }
    
    @Override
    public Collection<String> getExamples() {
        return NbtTagArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("0", "0b", "0l", "0.0", "\"foo\"", "{foo=bar}", "[0]");
        TAG_PARSER = SnbtGrammar.createParser((DynamicOps<Object>)NbtOps.INSTANCE);
    }
}
