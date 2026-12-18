/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.players;

import java.util.UUID;
import java.util.function.BiFunction;
import net.minecraft.server.players.NameAndId;

final class NameAndId$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String VUEIdJZfNz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NameAndId$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new NameAndId((UUID)object, (String)object2);
    }
}

