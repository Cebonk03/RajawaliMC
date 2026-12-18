/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.function.Function;
import net.minecraft.network.chat.HoverEvent;

final class HoverEvent$ShowEntity$$Lambda
implements Function {
    private static transient /* synthetic */ String krIpXwiCCq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HoverEvent$ShowEntity$$Lambda() {
    }

    public Object apply(Object object) {
        return new HoverEvent.ShowEntity((HoverEvent.EntityTooltipInfo)object);
    }
}

