/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.internal.parser.match;

import net.kyori.adventure.text.minimessage.internal.parser.TokenType;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnknownNullability;

public abstract class MatchedTokenConsumer<T> {
    protected final String input;
    private int lastIndex = -1;

    public MatchedTokenConsumer(@NotNull String input) {
        this.input = input;
    }

    @MustBeInvokedByOverriders
    public void accept(int start, int end, @NotNull TokenType tokenType) {
        this.lastIndex = end;
    }

    public abstract @UnknownNullability T result();

    public final int lastEndIndex() {
        return this.lastIndex;
    }
}

