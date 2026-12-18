/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.function.Function;
import net.minecraft.network.chat.HoverEvent;

final class HoverEvent$ShowItem$$Lambda
implements Function {
    private static transient /* synthetic */ String wnIBfhZERb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HoverEvent$ShowItem$$Lambda() {
    }

    public Object apply(Object object) {
        return ((HoverEvent.ShowItem)object).item();
    }
}

