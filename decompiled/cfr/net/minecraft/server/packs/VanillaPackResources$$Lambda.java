/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs;

import com.mojang.serialization.DataResult;
import java.util.function.Consumer;
import net.minecraft.server.packs.VanillaPackResources;

final class VanillaPackResources$$Lambda
implements Consumer {
    private final String arg$1;
    private static transient /* synthetic */ String VFmZGirgkT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VanillaPackResources$$Lambda(String string) {
        this.arg$1 = string;
    }

    public void accept(Object object) {
        VanillaPackResources.lambda$listResources$3(this.arg$1, (DataResult.Error)object);
    }
}

