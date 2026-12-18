/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.function.Function;
import net.minecraft.network.chat.ClickEvent;

final class ClickEvent$Action$$Lambda
implements Function {
    private static transient /* synthetic */ String SqKdsULFWW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClickEvent$Action$$Lambda() {
    }

    public Object apply(Object object) {
        return ClickEvent.Action.filterForSerialization((ClickEvent.Action)object);
    }
}

