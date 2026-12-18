/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.village.poi;

import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;

final class PoiTypes$$Lambda
implements Consumer {
    private final Holder arg$1;
    private static transient /* synthetic */ String ziXaCjaxdZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PoiTypes$$Lambda(Holder holder) {
        this.arg$1 = holder;
    }

    public void accept(Object object) {
        PoiTypes.lambda$registerBlockStates$4(this.arg$1, (BlockState)object);
    }
}

