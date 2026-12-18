// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import net.minecraft.util.parsing.packrat.ParseState;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.TagParser;
import com.mojang.serialization.Dynamic;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Rule;

public class TagParseRule<T> implements Rule<StringReader, Dynamic<?>>
{
    private final TagParser<T> parser;
    
    public TagParseRule(final DynamicOps<T> ops) {
        this.parser = TagParser.create(ops);
    }
    
    @Override
    public Dynamic<T> parse(final ParseState<StringReader> parseState) {
        parseState.input().skipWhitespace();
        final int i = parseState.mark();
        try {
            return new Dynamic<T>(this.parser.getOps(), this.parser.parseAsArgument(parseState.input()));
        }
        catch (final Exception var4) {
            parseState.errorCollector().store(i, var4);
            return null;
        }
    }
}
