// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.format;

import org.jetbrains.annotations.NotNull;
import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import net.kyori.adventure.internal.Internals;
import org.jetbrains.annotations.Nullable;
import net.kyori.examination.Examinable;

final class ShadowColorImpl implements ShadowColor, Examinable
{
    static final int NONE_VALUE = 0;
    static final ShadowColorImpl NONE;
    private final int value;
    
    ShadowColorImpl(final int value) {
        this.value = value;
    }
    
    @Override
    public int value() {
        return this.value;
    }
    
    @Override
    public boolean equals(@Nullable final Object other) {
        if (!(other instanceof ShadowColorImpl)) {
            return false;
        }
        final ShadowColorImpl that = (ShadowColorImpl)other;
        return this.value == that.value;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(this.value);
    }
    
    @Override
    public String toString() {
        return Internals.toString((Examinable)this);
    }
    
    @NotNull
    @Override
    public Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of(ExaminableProperty.of("value", this.value));
    }
    
    static {
        NONE = new ShadowColorImpl(0);
    }
}
