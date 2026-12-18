/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.network;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.server.network.Filterable;

final class Filterable$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String BHMDbPaqku = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Filterable$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new Filterable<Object>(object, (Optional)object2);
    }
}

