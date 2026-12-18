// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import net.minecraft.util.parsing.packrat.ParseState;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Rule;

public abstract class NumberRunParseRule implements Rule<StringReader, String>
{
    private final DelayedException<CommandSyntaxException> noValueError;
    private final DelayedException<CommandSyntaxException> underscoreNotAllowedError;
    
    public NumberRunParseRule(final DelayedException<CommandSyntaxException> noValueError, final DelayedException<CommandSyntaxException> underscoreNotAllowedError) {
        this.noValueError = noValueError;
        this.underscoreNotAllowedError = underscoreNotAllowedError;
    }
    
    @Override
    public String parse(final ParseState<StringReader> parseState) {
        final StringReader stringReader = parseState.input();
        stringReader.skipWhitespace();
        String string;
        int i;
        int cursor;
        for (string = stringReader.getString(), cursor = (i = stringReader.getCursor()); i < string.length() && this.isAccepted(string.charAt(i)); ++i) {}
        final int i2 = i - cursor;
        if (i2 == 0) {
            parseState.errorCollector().store(parseState.mark(), this.noValueError);
            return null;
        }
        if (string.charAt(cursor) != '_' && string.charAt(i - 1) != '_') {
            stringReader.setCursor(i);
            return string.substring(cursor, i);
        }
        parseState.errorCollector().store(parseState.mark(), this.underscoreNotAllowedError);
        return null;
    }
    
    protected abstract boolean isAccepted(final char p0);
}
