/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function3;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RandomizedIntStateProvider;

final class RandomizedIntStateProvider$$Lambda
implements Function3 {
    private static transient /* synthetic */ String wlOCEMBawd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RandomizedIntStateProvider$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new RandomizedIntStateProvider((BlockStateProvider)object, (String)object2, (IntProvider)object3);
    }
}

