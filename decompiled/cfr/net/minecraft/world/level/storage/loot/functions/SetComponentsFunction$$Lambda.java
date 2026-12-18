/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;

final class SetComponentsFunction$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String vVJMwBQlXh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetComponentsFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new SetComponentsFunction((List)object, (DataComponentPatch)object2);
    }
}

