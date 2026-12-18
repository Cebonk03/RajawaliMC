/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.parsing.packrat.commands;

import it.unimi.dsi.fastutil.chars.CharList;
import java.util.stream.Stream;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.SuggestionSupplier;
import net.minecraft.util.parsing.packrat.commands.StringReaderTerms;

final class StringReaderTerms$TerminalCharacters$$Lambda
implements SuggestionSupplier {
    private final CharList arg$1;
    private static transient /* synthetic */ String iNmwEdjWyX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StringReaderTerms$TerminalCharacters$$Lambda(CharList charList) {
        this.arg$1 = charList;
    }

    public Stream possibleValues(ParseState parseState) {
        return StringReaderTerms.TerminalCharacters.lambda$new$0(this.arg$1, parseState);
    }
}

