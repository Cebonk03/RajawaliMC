/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.enchantment.effects.SetBlockProperties;

final class SetBlockProperties$$Lambda
implements Function3 {
    private static transient /* synthetic */ String rwXLwEHDhE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetBlockProperties$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new SetBlockProperties((BlockItemStateProperties)object, (Vec3i)object2, (Optional)object3);
    }
}

