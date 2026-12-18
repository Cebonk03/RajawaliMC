/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.FillPlayerHead;

final class FillPlayerHead$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String PsBmFPPJjT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FillPlayerHead$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new FillPlayerHead((List)object, (LootContext.EntityTarget)object2);
    }
}

