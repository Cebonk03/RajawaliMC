/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.providers.number.BinomialDistributionGenerator;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class BinomialDistributionGenerator$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String NRSxQhKXkl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BinomialDistributionGenerator$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new BinomialDistributionGenerator((NumberProvider)object, (NumberProvider)object2);
    }
}

