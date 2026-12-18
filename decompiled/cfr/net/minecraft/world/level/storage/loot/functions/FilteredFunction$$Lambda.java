/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.world.level.storage.loot.functions.FilteredFunction;

final class FilteredFunction$$Lambda
implements Function4 {
    private static transient /* synthetic */ String vQwnWOOfwy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FilteredFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new FilteredFunction((List)object, (ItemPredicate)object2, (Optional)object3, (Optional)object4);
    }
}

