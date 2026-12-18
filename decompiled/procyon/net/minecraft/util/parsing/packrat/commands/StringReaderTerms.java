// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import java.util.stream.Stream;
import net.minecraft.util.parsing.packrat.Control;
import net.minecraft.util.parsing.packrat.Scope;
import net.minecraft.util.parsing.packrat.ParseState;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.IntFunction;
import net.minecraft.util.parsing.packrat.SuggestionSupplier;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;
import it.unimi.dsi.fastutil.chars.CharList;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Term;

public interface StringReaderTerms
{
    default Term<StringReader> word(final String value) {
        return new TerminalWord(value);
    }
    
    default Term<StringReader> character(final char value) {
        return new TerminalCharacters(CharList.of(value)) {
            @Override
            protected boolean isAccepted(final char character) {
                return value == character;
            }
        };
    }
    
    default Term<StringReader> characters(final char value1, final char value2) {
        return new TerminalCharacters(CharList.of(value1, value2)) {
            @Override
            protected boolean isAccepted(final char character) {
                return character == value1 || character == value2;
            }
        };
    }
    
    default StringReader createReader(final String input, final int cursor) {
        final StringReader stringReader = new StringReader(input);
        stringReader.setCursor(cursor);
        return stringReader;
    }
    
    public abstract static class TerminalCharacters implements Term<StringReader>
    {
        private final DelayedException<CommandSyntaxException> error;
        private final SuggestionSupplier<StringReader> suggestions;
        
        public TerminalCharacters(final CharList characters) {
            final String string = characters.intStream().mapToObj((IntFunction<?>)Character::toString).collect((Collector<? super Object, ?, String>)Collectors.joining("|"));
            this.error = DelayedException.create(CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect(), string);
            this.suggestions = (parseState -> characters.intStream().mapToObj((IntFunction<? extends String>)Character::toString));
        }
        
        @Override
        public boolean parse(final ParseState<StringReader> parseState, final Scope scope, final Control control) {
            parseState.input().skipWhitespace();
            final int i = parseState.mark();
            if (parseState.input().canRead() && this.isAccepted(parseState.input().read())) {
                return true;
            }
            parseState.errorCollector().store(i, this.suggestions, this.error);
            return false;
        }
        
        protected abstract boolean isAccepted(final char p0);
    }
    
    public static final class TerminalWord implements Term<StringReader>
    {
        private final String value;
        private final DelayedException<CommandSyntaxException> error;
        private final SuggestionSupplier<StringReader> suggestions;
        
        public TerminalWord(final String value) {
            this.value = value;
            this.error = DelayedException.create(CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect(), value);
            this.suggestions = (parseState -> Stream.of(value));
        }
        
        @Override
        public boolean parse(final ParseState<StringReader> parseState, final Scope scope, final Control control) {
            parseState.input().skipWhitespace();
            final int i = parseState.mark();
            final String unquotedString = parseState.input().readUnquotedString();
            if (!unquotedString.equals(this.value)) {
                parseState.errorCollector().store(i, this.suggestions, this.error);
                return false;
            }
            return true;
        }
        
        @Override
        public String toString() {
            return "terminal[" + this.value;
        }
    }
}
