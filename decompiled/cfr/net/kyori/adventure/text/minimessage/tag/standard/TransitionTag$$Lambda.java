/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.BiFunction;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.standard.TransitionTag;

final class TransitionTag$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String loaQyztMqu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TransitionTag$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return TransitionTag.create((ArgumentQueue)object, (Context)object2);
    }
}

