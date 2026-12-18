/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

final class HoverEvent$ShowText$$Lambda
implements Function {
    private static transient /* synthetic */ String nRwhyIrwXN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HoverEvent$ShowText$$Lambda() {
    }

    public Object apply(Object object) {
        return new HoverEvent.ShowText((Component)object);
    }
}

