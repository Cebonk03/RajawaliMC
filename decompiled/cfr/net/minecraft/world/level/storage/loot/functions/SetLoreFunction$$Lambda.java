/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.functions.ListOperation;
import net.minecraft.world.level.storage.loot.functions.SetLoreFunction;

final class SetLoreFunction$$Lambda
implements Function4 {
    private static transient /* synthetic */ String WEmEfUwIhf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetLoreFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new SetLoreFunction((List)object, (List)object2, (ListOperation)object3, (Optional)object4);
    }
}

