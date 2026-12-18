// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat.commands;

import java.util.function.Function;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.resources.Identifier;
import java.util.stream.Stream;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.SuggestionSupplier;

public interface ResourceSuggestion extends SuggestionSupplier<StringReader>
{
    Stream<Identifier> possibleResources();
    
    default Stream<String> possibleValues(final ParseState<StringReader> parseState) {
        return this.possibleResources().map((Function<? super Identifier, ? extends String>)Identifier::toString);
    }
}
