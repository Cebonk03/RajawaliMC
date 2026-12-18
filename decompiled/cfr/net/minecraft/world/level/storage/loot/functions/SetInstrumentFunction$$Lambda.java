/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.storage.loot.functions.SetInstrumentFunction;

final class SetInstrumentFunction$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String eSSITHlUUG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetInstrumentFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new SetInstrumentFunction((List)object, (TagKey)object2);
    }
}

