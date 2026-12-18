// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.Iterator;
import java.util.List;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.Unit;
import java.util.Optional;

public interface FormattedText
{
    public static final Optional<Unit> STOP_ITERATION = Optional.of(Unit.INSTANCE);
    public static final FormattedText EMPTY = new FormattedText() {
        @Override
        public <T> Optional<T> visit(final ContentConsumer<T> acceptor) {
            return Optional.empty();
        }
        
        @Override
        public <T> Optional<T> visit(final StyledContentConsumer<T> acceptor, final Style style) {
            return Optional.empty();
        }
    };
    
     <T> Optional<T> visit(final ContentConsumer<T> p0);
    
     <T> Optional<T> visit(final StyledContentConsumer<T> p0, final Style p1);
    
    default FormattedText of(final String text) {
        return new FormattedText() {
            @Override
            public <T> Optional<T> visit(final ContentConsumer<T> acceptor) {
                return acceptor.accept(text);
            }
            
            @Override
            public <T> Optional<T> visit(final StyledContentConsumer<T> acceptor, final Style style) {
                return acceptor.accept(style, text);
            }
        };
    }
    
    default FormattedText of(final String text, final Style style) {
        return new FormattedText() {
            @Override
            public <T> Optional<T> visit(final ContentConsumer<T> acceptor) {
                return acceptor.accept(text);
            }
            
            @Override
            public <T> Optional<T> visit(final StyledContentConsumer<T> acceptor, final Style style1) {
                return acceptor.accept(style.applyTo(style1), text);
            }
        };
    }
    
    default FormattedText composite(final FormattedText... elements) {
        return composite(ImmutableList.copyOf(elements));
    }
    
    default FormattedText composite(final List<? extends FormattedText> elements) {
        return new FormattedText() {
            @Override
            public <T> Optional<T> visit(final ContentConsumer<T> acceptor) {
                for (final FormattedText formattedText : elements) {
                    final Optional<T> optional = formattedText.visit(acceptor);
                    if (optional.isPresent()) {
                        return optional;
                    }
                }
                return Optional.empty();
            }
            
            @Override
            public <T> Optional<T> visit(final StyledContentConsumer<T> acceptor, final Style style) {
                for (final FormattedText formattedText : elements) {
                    final Optional<T> optional = formattedText.visit(acceptor, style);
                    if (optional.isPresent()) {
                        return optional;
                    }
                }
                return Optional.empty();
            }
        };
    }
    
    default String getString() {
        final StringBuilder stringBuilder = new StringBuilder();
        this.visit(content -> {
            stringBuilder.append(content);
            return Optional.empty();
        });
        return stringBuilder.toString();
    }
    
    public interface ContentConsumer<T>
    {
        Optional<T> accept(final String p0);
    }
    
    public interface StyledContentConsumer<T>
    {
        Optional<T> accept(final Style p0, final String p1);
    }
}
