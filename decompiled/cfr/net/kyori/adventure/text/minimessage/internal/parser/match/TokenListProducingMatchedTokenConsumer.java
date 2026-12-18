/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.internal.parser.match;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.kyori.adventure.text.minimessage.internal.parser.Token;
import net.kyori.adventure.text.minimessage.internal.parser.TokenType;
import net.kyori.adventure.text.minimessage.internal.parser.match.MatchedTokenConsumer;
import org.jetbrains.annotations.NotNull;

public final class TokenListProducingMatchedTokenConsumer
extends MatchedTokenConsumer<List<Token>> {
    private List<Token> result = null;
    private static transient /* synthetic */ String ZMbvYOBtfV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TokenListProducingMatchedTokenConsumer(@NotNull String input) {
        super(input);
    }

    @Override
    public void accept(int start, int end, @NotNull TokenType tokenType) {
        super.accept(start, end, tokenType);
        if (this.result == null) {
            this.result = new ArrayList<Token>();
        }
        this.result.add(new Token(start, end, tokenType));
    }

    @Override
    @NotNull
    public List<Token> result() {
        return this.result == null ? Collections.emptyList() : this.result;
    }
}

