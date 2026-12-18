/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.heightproviders.HeightProviderType;

final class HeightProviderType$$Lambda
implements HeightProviderType {
    private final MapCodec arg$1;
    private static transient /* synthetic */ String CrcVhoqsVi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HeightProviderType$$Lambda(MapCodec mapCodec) {
        this.arg$1 = mapCodec;
    }

    public MapCodec codec() {
        return HeightProviderType.lambda$register$0(this.arg$1);
    }
}

