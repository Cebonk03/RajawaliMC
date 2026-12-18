/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.standard.AbstractColorChangingTag;

final class GradientTag$$Lambda
implements Function {
    private static transient /* synthetic */ String uFXarhnXNQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GradientTag$$Lambda() {
    }

    public Object apply(Object object) {
        return AbstractColorChangingTag.claimComponent((Component)object);
    }
}

