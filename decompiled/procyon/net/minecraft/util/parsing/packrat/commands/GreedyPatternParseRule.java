// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import java.util.regex.Matcher;
import net.minecraft.util.parsing.packrat.ParseState;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;
import java.util.regex.Pattern;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Rule;

public final class GreedyPatternParseRule implements Rule<StringReader, String>
{
    private final Pattern pattern;
    private final DelayedException<CommandSyntaxException> error;
    
    public GreedyPatternParseRule(final Pattern pattern, final DelayedException<CommandSyntaxException> error) {
        this.pattern = pattern;
        this.error = error;
    }
    
    @Override
    public String parse(final ParseState<StringReader> parseState) {
        final StringReader stringReader = parseState.input();
        final String string = stringReader.getString();
        final Matcher matcher = this.pattern.matcher(string).region(stringReader.getCursor(), string.length());
        if (!matcher.lookingAt()) {
            parseState.errorCollector().store(parseState.mark(), this.error);
            return null;
        }
        stringReader.setCursor(matcher.end());
        return matcher.group(0);
    }
}
