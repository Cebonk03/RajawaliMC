/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.BiConsumer;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import net.kyori.adventure.text.minimessage.tag.standard.InsertionTag;

final class InsertionTag$$Lambda
implements BiConsumer {
    private static transient /* synthetic */ String WGYftGDCZe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InsertionTag$$Lambda() {
    }

    public void accept(Object object, Object object2) {
        InsertionTag.emit((String)object, (TokenEmitter)object2);
    }
}

