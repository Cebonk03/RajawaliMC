/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.standard.TranslatableFallbackTag;

final class TranslatableFallbackTag$$Lambda
implements Function {
    private static transient /* synthetic */ String NCwTXyyget = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TranslatableFallbackTag$$Lambda() {
    }

    public Object apply(Object object) {
        return TranslatableFallbackTag.claim((Component)object);
    }
}

