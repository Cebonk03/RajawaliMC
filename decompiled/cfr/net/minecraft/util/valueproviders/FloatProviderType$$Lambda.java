/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.valueproviders;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.valueproviders.FloatProviderType;

final class FloatProviderType$$Lambda
implements FloatProviderType {
    private final MapCodec arg$1;
    private static transient /* synthetic */ String PPwoRCnESy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FloatProviderType$$Lambda(MapCodec mapCodec) {
        this.arg$1 = mapCodec;
    }

    public MapCodec codec() {
        return FloatProviderType.lambda$register$0(this.arg$1);
    }
}

