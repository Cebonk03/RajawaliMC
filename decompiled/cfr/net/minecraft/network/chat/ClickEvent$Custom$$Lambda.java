/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.resources.Identifier;

final class ClickEvent$Custom$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String DTvSbwPQhe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClickEvent$Custom$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ClickEvent.Custom((Identifier)object, (Optional)object2);
    }
}

