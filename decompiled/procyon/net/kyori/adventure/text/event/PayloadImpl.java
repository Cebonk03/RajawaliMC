// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.event;

import java.util.Objects;
import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import net.kyori.examination.Examinable;
import net.kyori.adventure.internal.Internals;

abstract class PayloadImpl implements ClickEvent.Payload
{
    @Override
    public String toString() {
        return Internals.toString((Examinable)this);
    }
    
    static final class TextImpl extends PayloadImpl implements Text
    {
        private final String value;
        
        TextImpl(@NotNull final String value) {
            this.value = value;
        }
        
        @NotNull
        @Override
        public String value() {
            return this.value;
        }
        
        @NotNull
        @Override
        public Stream<? extends ExaminableProperty> examinableProperties() {
            return Stream.of(ExaminableProperty.of("value", this.value));
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || this.getClass() != other.getClass()) {
                return false;
            }
            final TextImpl that = (TextImpl)other;
            return Objects.equals(this.value, that.value);
        }
        
        @Override
        public int hashCode() {
            return this.value.hashCode();
        }
    }
}
