/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.advancements.criterion.BlockPredicate;
import net.minecraft.advancements.criterion.DataComponentMatchers;

final class BlockPredicate$$Lambda
implements Function4 {
    private static transient /* synthetic */ String uPZpHFFkgV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new BlockPredicate((Optional)object, (Optional)object2, (Optional)object3, (DataComponentMatchers)object4);
    }
}

