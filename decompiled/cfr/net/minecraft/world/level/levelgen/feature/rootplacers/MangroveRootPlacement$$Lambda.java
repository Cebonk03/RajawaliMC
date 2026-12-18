/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.util.Function6;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacement;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class MangroveRootPlacement$$Lambda
implements Function6 {
    private static transient /* synthetic */ String opTbHRKcxa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MangroveRootPlacement$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new MangroveRootPlacement((HolderSet)object, (HolderSet)object2, (BlockStateProvider)object3, (Integer)object4, (Integer)object5, ((Float)object6).floatValue());
    }
}

