/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component;

import java.util.function.Function;
import net.minecraft.core.component.DataComponentType;

final class DataComponentType$$Lambda
implements Function {
    private static transient /* synthetic */ String vfQAUotWXp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataComponentType$$Lambda() {
    }

    public Object apply(Object object) {
        return ((DataComponentType)object).codecOrThrow();
    }
}

