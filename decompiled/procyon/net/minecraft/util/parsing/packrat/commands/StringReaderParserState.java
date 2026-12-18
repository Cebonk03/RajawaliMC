// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import net.minecraft.util.parsing.packrat.ErrorCollector;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.CachedParseState;

public class StringReaderParserState extends CachedParseState<StringReader>
{
    private final StringReader input;
    
    public StringReaderParserState(final ErrorCollector<StringReader> errorCollector, final StringReader input) {
        super(errorCollector);
        this.input = input;
    }
    
    @Override
    public StringReader input() {
        return this.input;
    }
    
    @Override
    public int mark() {
        return this.input.getCursor();
    }
    
    @Override
    public void restore(final int cursor) {
        this.input.setCursor(cursor);
    }
}
