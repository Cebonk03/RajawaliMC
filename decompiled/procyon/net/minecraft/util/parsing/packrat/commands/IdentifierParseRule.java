// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Rule;

public class IdentifierParseRule implements Rule<StringReader, Identifier>
{
    public static final Rule<StringReader, Identifier> INSTANCE;
    
    private IdentifierParseRule() {
    }
    
    @Override
    public Identifier parse(final ParseState<StringReader> parseState) {
        parseState.input().skipWhitespace();
        try {
            return Identifier.readNonEmpty(parseState.input());
        }
        catch (final CommandSyntaxException var3) {
            return null;
        }
    }
    
    static {
        INSTANCE = new IdentifierParseRule();
    }
}
