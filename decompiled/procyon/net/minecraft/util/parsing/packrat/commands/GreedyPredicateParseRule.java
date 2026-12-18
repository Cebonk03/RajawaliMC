// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import net.minecraft.util.parsing.packrat.ParseState;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Rule;

public abstract class GreedyPredicateParseRule implements Rule<StringReader, String>
{
    private final int minSize;
    private final int maxSize;
    private final DelayedException<CommandSyntaxException> error;
    
    public GreedyPredicateParseRule(final int minSize, final DelayedException<CommandSyntaxException> error) {
        this(minSize, Integer.MAX_VALUE, error);
    }
    
    public GreedyPredicateParseRule(final int minSize, final int maxSize, final DelayedException<CommandSyntaxException> error) {
        this.minSize = minSize;
        this.maxSize = maxSize;
        this.error = error;
    }
    
    @Override
    public String parse(final ParseState<StringReader> parseState) {
        final StringReader stringReader = parseState.input();
        String string;
        int i;
        int cursor;
        for (string = stringReader.getString(), cursor = (i = stringReader.getCursor()); i < string.length() && this.isAccepted(string.charAt(i)) && i - cursor < this.maxSize; ++i) {}
        final int i2 = i - cursor;
        if (i2 < this.minSize) {
            parseState.errorCollector().store(parseState.mark(), this.error);
            return null;
        }
        stringReader.setCursor(i);
        return string.substring(cursor, i);
    }
    
    protected abstract boolean isAccepted(final char p0);
}
