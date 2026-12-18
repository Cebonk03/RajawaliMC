/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.storage.loot.functions.SetBannerPatternFunction;

final class SetBannerPatternFunction$$Lambda
implements Function3 {
    private static transient /* synthetic */ String pdogzMBRvb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetBannerPatternFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new SetBannerPatternFunction((List)object, (BannerPatternLayers)object2, (Boolean)object3);
    }
}

