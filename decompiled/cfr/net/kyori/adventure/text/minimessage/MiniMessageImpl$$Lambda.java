/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage;

import java.util.function.UnaryOperator;
import net.kyori.adventure.text.Component;

final class MiniMessageImpl$$Lambda
implements UnaryOperator {
    private static transient /* synthetic */ String cxTwdxOXSY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MiniMessageImpl$$Lambda() {
    }

    @Override
    public Object apply(Object object) {
        return ((Component)object).compact();
    }
}

