/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.world.item.component.BlocksAttacks;

final class BlocksAttacks$DamageReduction$$Lambda
implements Function4 {
    private static transient /* synthetic */ String NIGRPQbeEd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlocksAttacks$DamageReduction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new BlocksAttacks.DamageReduction(((Float)object).floatValue(), (Optional)object2, ((Float)object3).floatValue(), ((Float)object4).floatValue());
    }
}

