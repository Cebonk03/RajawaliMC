/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.standard.AbstractColorChangingTag;

final class RainbowTag$$Lambda
implements Function {
    private static transient /* synthetic */ String fuJFExfcFe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RainbowTag$$Lambda() {
    }

    public Object apply(Object object) {
        return AbstractColorChangingTag.claimComponent((Component)object);
    }
}

