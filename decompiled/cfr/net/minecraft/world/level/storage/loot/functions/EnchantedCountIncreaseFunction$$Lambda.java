/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class EnchantedCountIncreaseFunction$$Lambda
implements Function4 {
    private static transient /* synthetic */ String nGPkXelVDt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantedCountIncreaseFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new EnchantedCountIncreaseFunction((List)object, (Holder)object2, (NumberProvider)object3, (Integer)object4);
    }
}

