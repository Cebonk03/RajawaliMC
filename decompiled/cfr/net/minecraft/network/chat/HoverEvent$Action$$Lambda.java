/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.function.Function;
import net.minecraft.network.chat.HoverEvent;

final class HoverEvent$Action$$Lambda
implements Function {
    private static transient /* synthetic */ String ZvNLJdlccT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HoverEvent$Action$$Lambda() {
    }

    public Object apply(Object object) {
        return HoverEvent.Action.filterForSerialization((HoverEvent.Action)object);
    }
}

