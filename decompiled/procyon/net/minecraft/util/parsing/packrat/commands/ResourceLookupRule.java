// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import net.minecraft.util.parsing.packrat.SuggestionSupplier;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.util.parsing.packrat.ParseState;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;
import net.minecraft.resources.Identifier;
import net.minecraft.util.parsing.packrat.NamedRule;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Rule;

public abstract class ResourceLookupRule<C, V> implements Rule<StringReader, V>, ResourceSuggestion
{
    private final NamedRule<StringReader, Identifier> idParser;
    protected final C context;
    private final DelayedException<CommandSyntaxException> error;
    
    protected ResourceLookupRule(final NamedRule<StringReader, Identifier> idParser, final C context) {
        this.idParser = idParser;
        this.context = context;
        this.error = DelayedException.create(Identifier.ERROR_INVALID);
    }
    
    @Override
    public V parse(final ParseState<StringReader> parseState) {
        parseState.input().skipWhitespace();
        final int i = parseState.mark();
        final Identifier identifier = parseState.parse(this.idParser);
        if (identifier != null) {
            try {
                return this.validateElement(parseState.input(), identifier);
            }
            catch (final Exception var5) {
                parseState.errorCollector().store(i, this, var5);
                return null;
            }
        }
        parseState.errorCollector().store(i, this, this.error);
        return null;
    }
    
    protected abstract V validateElement(final ImmutableStringReader p0, final Identifier p1) throws Exception;
}
