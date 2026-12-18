/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.ClickEvent;

final class ClickEvent$ShowDialog$$Lambda
implements Function {
    private static transient /* synthetic */ String QLkGJeZdcE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClickEvent$ShowDialog$$Lambda() {
    }

    public Object apply(Object object) {
        return new ClickEvent.ShowDialog((Holder)object);
    }
}

