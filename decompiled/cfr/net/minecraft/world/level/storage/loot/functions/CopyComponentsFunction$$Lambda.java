/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponentType;

final class CopyComponentsFunction$$Lambda
implements Predicate {
    private final List arg$1;
    private static transient /* synthetic */ String ReBGsqLFEt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CopyComponentsFunction$$Lambda(List list) {
        this.arg$1 = list;
    }

    public boolean test(Object object) {
        return this.arg$1.contains((DataComponentType)object);
    }
}

