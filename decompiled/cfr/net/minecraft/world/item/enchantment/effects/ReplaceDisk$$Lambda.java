/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function6;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.ReplaceDisk;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class ReplaceDisk$$Lambda
implements Function6 {
    private static transient /* synthetic */ String wunauKCSEB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ReplaceDisk$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new ReplaceDisk((LevelBasedValue)object, (LevelBasedValue)object2, (Vec3i)object3, (Optional)object4, (BlockStateProvider)object5, (Optional)object6);
    }
}

