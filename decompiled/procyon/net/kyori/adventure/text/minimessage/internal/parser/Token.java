// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.internal.parser;

import net.kyori.adventure.internal.Internals;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import java.util.List;
import net.kyori.examination.Examinable;

public final class Token implements Examinable
{
    private final int startIndex;
    private final int endIndex;
    private final TokenType type;
    private List<Token> childTokens;
    
    public Token(final int startIndex, final int endIndex, final TokenType type) {
        this.childTokens = null;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.type = type;
    }
    
    public int startIndex() {
        return this.startIndex;
    }
    
    public int endIndex() {
        return this.endIndex;
    }
    
    public TokenType type() {
        return this.type;
    }
    
    public List<Token> childTokens() {
        return this.childTokens;
    }
    
    public void childTokens(final List<Token> childTokens) {
        this.childTokens = childTokens;
    }
    
    public CharSequence get(final CharSequence message) {
        return message.subSequence(this.startIndex, this.endIndex);
    }
    
    @NotNull
    @Override
    public Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of((ExaminableProperty[])new ExaminableProperty[] { ExaminableProperty.of("startIndex", this.startIndex), ExaminableProperty.of("endIndex", this.endIndex), ExaminableProperty.of("type", (Object)this.type) });
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Token)) {
            return false;
        }
        final Token that = (Token)other;
        return this.startIndex == that.startIndex && this.endIndex == that.endIndex && this.type == that.type;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.startIndex, this.endIndex, this.type);
    }
    
    @Override
    public String toString() {
        return Internals.toString((Examinable)this);
    }
}
