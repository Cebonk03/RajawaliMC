/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;

final class Consumable$$Lambda
implements Function5 {
    private static transient /* synthetic */ String wqerrmlNRS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Consumable$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new Consumable(((Float)object).floatValue(), (ItemUseAnimation)object2, (Holder)object3, (Boolean)object4, (List)object5);
    }
}

