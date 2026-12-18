/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.function.Function;
import net.minecraft.network.chat.ClickEvent;

final class ClickEvent$CopyToClipboard$$Lambda
implements Function {
    private static transient /* synthetic */ String bSroMvlDLC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClickEvent$CopyToClipboard$$Lambda() {
    }

    public Object apply(Object object) {
        return new ClickEvent.CopyToClipboard((String)object);
    }
}

