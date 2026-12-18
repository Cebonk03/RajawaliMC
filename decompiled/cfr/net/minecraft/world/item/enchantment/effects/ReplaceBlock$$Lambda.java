/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.enchantment.effects.ReplaceBlock;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class ReplaceBlock$$Lambda
implements Function4 {
    private static transient /* synthetic */ String kUYLqotVXJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ReplaceBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new ReplaceBlock((Vec3i)object, (Optional)object2, (BlockStateProvider)object3, (Optional)object4);
    }
}

