/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.entries;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;

final class CompositeEntryBase$$Lambda
implements BiFunction {
    private final CompositeEntryBase.CompositeEntryConstructor arg$1;
    private static transient /* synthetic */ String xPLXYsNosc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CompositeEntryBase$$Lambda(CompositeEntryBase.CompositeEntryConstructor compositeEntryConstructor) {
        this.arg$1 = compositeEntryConstructor;
    }

    public Object apply(Object object, Object object2) {
        return this.arg$1.create((List)object, (List)object2);
    }
}

