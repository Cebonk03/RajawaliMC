/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.item.component.BlocksAttacks;

final class BlocksAttacks$ItemDamageFunction$$Lambda
implements Function3 {
    private static transient /* synthetic */ String aNbWjHAAlc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlocksAttacks$ItemDamageFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new BlocksAttacks.ItemDamageFunction(((Float)object).floatValue(), ((Float)object2).floatValue(), ((Float)object3).floatValue());
    }
}

