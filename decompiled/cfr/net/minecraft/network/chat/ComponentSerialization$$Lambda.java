/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.List;
import java.util.function.Function;
import net.minecraft.network.chat.ComponentSerialization;

final class ComponentSerialization$$Lambda
implements Function {
    private static transient /* synthetic */ String KXCXFJkvym = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ComponentSerialization$$Lambda() {
    }

    public Object apply(Object object) {
        return ComponentSerialization.createFromList((List)object);
    }
}

