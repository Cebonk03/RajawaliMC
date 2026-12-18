/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

final class PlacementModifierType$$Lambda
implements PlacementModifierType {
    private final MapCodec arg$1;
    private static transient /* synthetic */ String AuKBsWXxVb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlacementModifierType$$Lambda(MapCodec mapCodec) {
        this.arg$1 = mapCodec;
    }

    public MapCodec codec() {
        return PlacementModifierType.lambda$register$0(this.arg$1);
    }
}

