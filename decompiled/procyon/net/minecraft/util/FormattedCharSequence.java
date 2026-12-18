// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.Iterator;
import java.util.Collection;
import java.util.List;
import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import net.minecraft.network.chat.Style;

@FunctionalInterface
public interface FormattedCharSequence
{
    public static final FormattedCharSequence EMPTY = sink -> true;
    
    boolean accept(final FormattedCharSink p0);
    
    default FormattedCharSequence codepoint(final int codePoint, final Style style) {
        return sink -> sink.accept(0, style, codePoint);
    }
    
    default FormattedCharSequence forward(final String text, final Style style) {
        return text.isEmpty() ? FormattedCharSequence.EMPTY : (sink -> StringDecomposer.iterate(text, style, sink));
    }
    
    default FormattedCharSequence forward(final String text, final Style style, final Int2IntFunction codePointMapper) {
        return text.isEmpty() ? FormattedCharSequence.EMPTY : (sink -> StringDecomposer.iterate(text, style, decorateOutput(sink, codePointMapper)));
    }
    
    default FormattedCharSequence backward(final String text, final Style style) {
        return text.isEmpty() ? FormattedCharSequence.EMPTY : (sink -> StringDecomposer.iterateBackwards(text, style, sink));
    }
    
    default FormattedCharSequence backward(final String text, final Style style, final Int2IntFunction codePointMapper) {
        return text.isEmpty() ? FormattedCharSequence.EMPTY : (sink -> StringDecomposer.iterateBackwards(text, style, decorateOutput(sink, codePointMapper)));
    }
    
    default FormattedCharSink decorateOutput(final FormattedCharSink sink, final Int2IntFunction codePointMapper) {
        return (index, style, codePoint) -> sink.accept(index, style, codePointMapper.apply(codePoint));
    }
    
    default FormattedCharSequence composite() {
        return FormattedCharSequence.EMPTY;
    }
    
    default FormattedCharSequence composite(final FormattedCharSequence sequence) {
        return sequence;
    }
    
    default FormattedCharSequence composite(final FormattedCharSequence first, final FormattedCharSequence second) {
        return fromPair(first, second);
    }
    
    default FormattedCharSequence composite(final FormattedCharSequence... parts) {
        return fromList(ImmutableList.copyOf(parts));
    }
    
    default FormattedCharSequence composite(final List<FormattedCharSequence> parts) {
        final int size = parts.size();
        switch (size) {
            case 0: {
                return FormattedCharSequence.EMPTY;
            }
            case 1: {
                return parts.get(0);
            }
            case 2: {
                return fromPair(parts.get(0), parts.get(1));
            }
            default: {
                return fromList((List<FormattedCharSequence>)ImmutableList.copyOf((Collection<?>)parts));
            }
        }
    }
    
    default FormattedCharSequence fromPair(final FormattedCharSequence first, final FormattedCharSequence second) {
        return sink -> first.accept(sink) && second.accept(sink);
    }
    
    default FormattedCharSequence fromList(final List<FormattedCharSequence> parts) {
        return sink -> {
            parts.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final FormattedCharSequence formattedCharSequence = iterator.next();
                if (!formattedCharSequence.accept(sink)) {
                    return false;
                }
            }
            return true;
        };
    }
}
