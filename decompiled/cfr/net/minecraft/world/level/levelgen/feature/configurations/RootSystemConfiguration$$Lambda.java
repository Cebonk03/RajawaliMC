/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function13;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.RootSystemConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class RootSystemConfiguration$$Lambda
implements Function13 {
    private static transient /* synthetic */ String IVnSjNTmwF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RootSystemConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10, Object object11, Object object12, Object object13) {
        return new RootSystemConfiguration((Holder)object, (Integer)object2, (Integer)object3, (TagKey)object4, (BlockStateProvider)object5, (Integer)object6, (Integer)object7, (Integer)object8, (Integer)object9, (BlockStateProvider)object10, (Integer)object11, (Integer)object12, (BlockPredicate)object13);
    }
}

