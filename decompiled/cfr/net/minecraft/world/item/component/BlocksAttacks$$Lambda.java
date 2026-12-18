/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function7;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.component.BlocksAttacks;

final class BlocksAttacks$$Lambda
implements Function7 {
    private static transient /* synthetic */ String HttmPwmTHa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlocksAttacks$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7) {
        return new BlocksAttacks(((Float)object).floatValue(), ((Float)object2).floatValue(), (List)object3, (BlocksAttacks.ItemDamageFunction)object4, (Optional)object5, (Optional)object6, (Optional)object7);
    }
}

