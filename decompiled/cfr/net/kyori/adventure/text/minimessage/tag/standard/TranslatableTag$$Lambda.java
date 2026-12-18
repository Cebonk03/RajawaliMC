/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.minimessage.internal.serializer.Emitable;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import net.kyori.adventure.text.minimessage.tag.standard.TranslatableTag;

final class TranslatableTag$$Lambda
implements Emitable {
    private final TranslatableComponent arg$1;
    private static transient /* synthetic */ String EEmTaCfMsi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TranslatableTag$$Lambda(TranslatableComponent translatableComponent) {
        this.arg$1 = translatableComponent;
    }

    @Override
    public void emit(TokenEmitter tokenEmitter) {
        TranslatableTag.lambda$claim$0(this.arg$1, tokenEmitter);
    }
}

