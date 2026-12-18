/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function4;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class AttachedStemBlock$$Lambda
implements Function4 {
    private static transient /* synthetic */ String ukrzFIzxvg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttachedStemBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new AttachedStemBlock((ResourceKey)object, (ResourceKey)object2, (ResourceKey)object3, (BlockBehaviour.Properties)object4);
    }
}

