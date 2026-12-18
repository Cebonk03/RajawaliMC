/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class EnchantWithLevelsFunction$$Lambda
implements Function3 {
    private static transient /* synthetic */ String qJbEVqIrXP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantWithLevelsFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new EnchantWithLevelsFunction((List)object, (NumberProvider)object2, (Optional)object3);
    }
}

