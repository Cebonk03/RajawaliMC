/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.valueproviders;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.valueproviders.IntProviderType;

final class IntProviderType$$Lambda
implements IntProviderType {
    private final MapCodec arg$1;
    private static transient /* synthetic */ String ZBaOavtXaC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IntProviderType$$Lambda(MapCodec mapCodec) {
        this.arg$1 = mapCodec;
    }

    public MapCodec codec() {
        return IntProviderType.lambda$register$0(this.arg$1);
    }
}

