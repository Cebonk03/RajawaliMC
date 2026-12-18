/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;

final class EnchantRandomlyFunction$$Lambda
implements Function3 {
    private static transient /* synthetic */ String gHexpLLHaQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantRandomlyFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new EnchantRandomlyFunction((List)object, (Optional)object2, (Boolean)object3);
    }
}

