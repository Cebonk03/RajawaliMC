/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.predicates.WeatherCheck;

final class WeatherCheck$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String jjskZzwGHu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatherCheck$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WeatherCheck((Optional)object, (Optional)object2);
    }
}

