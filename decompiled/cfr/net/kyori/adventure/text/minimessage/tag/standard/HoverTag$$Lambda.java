/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.BiConsumer;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import net.kyori.adventure.text.minimessage.tag.standard.HoverTag;

final class HoverTag$$Lambda
implements BiConsumer {
    private static transient /* synthetic */ String BFvhUmfddC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HoverTag$$Lambda() {
    }

    public void accept(Object object, Object object2) {
        HoverTag.emit((HoverEvent)object, (TokenEmitter)object2);
    }
}

