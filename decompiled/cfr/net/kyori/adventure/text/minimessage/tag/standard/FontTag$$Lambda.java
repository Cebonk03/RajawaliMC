/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.BiConsumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import net.kyori.adventure.text.minimessage.tag.standard.FontTag;

final class FontTag$$Lambda
implements BiConsumer {
    private static transient /* synthetic */ String BRNXBdTDFi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FontTag$$Lambda() {
    }

    public void accept(Object object, Object object2) {
        FontTag.emit((Key)object, (TokenEmitter)object2);
    }
}

