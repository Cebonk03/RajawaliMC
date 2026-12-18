/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.functions.FunctionReference;

final class FunctionReference$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String VBOhsmpdyg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FunctionReference$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new FunctionReference((List)object, (ResourceKey)object2);
    }
}

