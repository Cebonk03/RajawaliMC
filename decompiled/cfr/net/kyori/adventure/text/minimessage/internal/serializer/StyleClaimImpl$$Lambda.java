/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.internal.serializer;

import net.kyori.adventure.text.minimessage.internal.serializer.Emitable;
import net.kyori.adventure.text.minimessage.internal.serializer.StyleClaimImpl;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;

final class StyleClaimImpl$$Lambda
implements Emitable {
    private final StyleClaimImpl arg$1;
    private final Object arg$2;
    private static transient /* synthetic */ String fXpNgEFUsc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StyleClaimImpl$$Lambda(StyleClaimImpl styleClaimImpl, Object object) {
        this.arg$1 = styleClaimImpl;
        this.arg$2 = object;
    }

    @Override
    public void emit(TokenEmitter tokenEmitter) {
        this.arg$1.lambda$apply$0(this.arg$2, tokenEmitter);
    }
}

