/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.world.item.component.UseCooldown;

final class UseCooldown$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String wUPlSXOxYh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private UseCooldown$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new UseCooldown(((Float)object).floatValue(), (Optional)object2);
    }
}

