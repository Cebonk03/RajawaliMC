/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class SetItemCountFunction$$Lambda
implements Function3 {
    private static transient /* synthetic */ String MKMJxVINxy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetItemCountFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new SetItemCountFunction((List)object, (NumberProvider)object2, (Boolean)object3);
    }
}

