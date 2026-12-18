// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.internal.parser.match;

import java.util.Collections;
import java.util.ArrayList;
import net.kyori.adventure.text.minimessage.internal.parser.TokenType;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.minimessage.internal.parser.Token;
import java.util.List;

public final class TokenListProducingMatchedTokenConsumer extends MatchedTokenConsumer<List<Token>>
{
    private List<Token> result;
    
    public TokenListProducingMatchedTokenConsumer(@NotNull final String input) {
        super(input);
        this.result = null;
    }
    
    @Override
    public void accept(final int start, final int end, @NotNull final TokenType tokenType) {
        super.accept(start, end, tokenType);
        if (this.result == null) {
            this.result = new ArrayList<Token>();
        }
        this.result.add(new Token(start, end, tokenType));
    }
    
    @NotNull
    @Override
    public List<Token> result() {
        return (this.result == null) ? Collections.emptyList() : this.result;
    }
}
