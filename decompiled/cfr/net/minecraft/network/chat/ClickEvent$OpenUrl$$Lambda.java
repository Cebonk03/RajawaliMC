/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.net.URI;
import java.util.function.Function;
import net.minecraft.network.chat.ClickEvent;

final class ClickEvent$OpenUrl$$Lambda
implements Function {
    private static transient /* synthetic */ String FANwbHwUxE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClickEvent$OpenUrl$$Lambda() {
    }

    public Object apply(Object object) {
        return new ClickEvent.OpenUrl((URI)object);
    }
}

