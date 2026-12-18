// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import net.minecraft.util.parsing.packrat.ParseState;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Rule;

public class UnquotedStringParseRule implements Rule<StringReader, String>
{
    private final int minSize;
    private final DelayedException<CommandSyntaxException> error;
    
    public UnquotedStringParseRule(final int minSize, final DelayedException<CommandSyntaxException> error) {
        this.minSize = minSize;
        this.error = error;
    }
    
    @Override
    public String parse(final ParseState<StringReader> parseState) {
        parseState.input().skipWhitespace();
        final int i = parseState.mark();
        final String unquotedString = parseState.input().readUnquotedString();
        if (unquotedString.length() < this.minSize) {
            parseState.errorCollector().store(i, this.error);
            return null;
        }
        return unquotedString;
    }
}
