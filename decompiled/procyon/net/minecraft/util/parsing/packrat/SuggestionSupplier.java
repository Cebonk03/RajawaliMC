// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

import java.util.stream.Stream;

public interface SuggestionSupplier<S>
{
    Stream<String> possibleValues(final ParseState<S> p0);
    
    default <S> SuggestionSupplier<S> empty() {
        return parseState -> Stream.empty();
    }
}
