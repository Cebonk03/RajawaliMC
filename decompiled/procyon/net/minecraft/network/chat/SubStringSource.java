// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.Optional;
import net.minecraft.util.StringDecomposer;
import java.util.function.UnaryOperator;
import com.google.common.collect.Lists;
import net.minecraft.util.FormattedCharSequence;
import java.util.Collection;
import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.List;

public class SubStringSource
{
    private final String plainText;
    private final List<Style> charStyles;
    private final Int2IntFunction reverseCharModifier;
    
    private SubStringSource(final String plainText, final List<Style> charStyles, final Int2IntFunction reverseCharModifier) {
        this.plainText = plainText;
        this.charStyles = (List<Style>)ImmutableList.copyOf((Collection<?>)charStyles);
        this.reverseCharModifier = reverseCharModifier;
    }
    
    public String getPlainText() {
        return this.plainText;
    }
    
    public List<FormattedCharSequence> substring(final int fromIndex, final int toIndex, final boolean reversed) {
        if (toIndex == 0) {
            return (List<FormattedCharSequence>)ImmutableList.of();
        }
        final List<FormattedCharSequence> list = (List<FormattedCharSequence>)Lists.newArrayList();
        Style style = this.charStyles.get(fromIndex);
        int i = fromIndex;
        for (int i2 = 1; i2 < toIndex; ++i2) {
            final int i3 = fromIndex + i2;
            final Style style2 = this.charStyles.get(i3);
            if (!style2.equals(style)) {
                final String sub = this.plainText.substring(i, i3);
                list.add(reversed ? FormattedCharSequence.backward(sub, style, this.reverseCharModifier) : FormattedCharSequence.forward(sub, style));
                style = style2;
                i = i3;
            }
        }
        if (i < fromIndex + toIndex) {
            final String sub2 = this.plainText.substring(i, fromIndex + toIndex);
            list.add(reversed ? FormattedCharSequence.backward(sub2, style, this.reverseCharModifier) : FormattedCharSequence.forward(sub2, style));
        }
        return reversed ? Lists.reverse(list) : list;
    }
    
    public static SubStringSource create(final FormattedText formattedText) {
        return create(formattedText, modifier -> modifier, text -> text);
    }
    
    public static SubStringSource create(final FormattedText formattedText, final Int2IntFunction reverseCharModifier, final UnaryOperator<String> textTransformer) {
        final StringBuilder stringBuilder = new StringBuilder();
        final List<Style> list = (List<Style>)Lists.newArrayList();
        formattedText.visit((style, content) -> {
            StringDecomposer.iterateFormatted(content, style, (positionInCurrentSequence, style1, codePoint) -> {
                stringBuilder.appendCodePoint(codePoint);
                for (int i = Character.charCount(codePoint), i2 = 0; i2 < i; ++i2) {
                    list.add(style1);
                }
                return 1 != 0;
            });
            return Optional.empty();
        }, Style.EMPTY);
        return new SubStringSource(textTransformer.apply(stringBuilder.toString()), list, reverseCharModifier);
    }
}
