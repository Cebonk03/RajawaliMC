/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.resources;

import com.mojang.serialization.DynamicOps;
import java.util.function.Function;
import net.minecraft.resources.RegistryFileCodec;

final class RegistryFileCodec$$Lambda
implements Function {
    private final RegistryFileCodec arg$1;
    private final DynamicOps arg$2;
    private final Object arg$3;
    private static transient /* synthetic */ String CzXPtSftpm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegistryFileCodec$$Lambda(RegistryFileCodec registryFileCodec, DynamicOps dynamicOps, Object object) {
        this.arg$1 = registryFileCodec;
        this.arg$2 = dynamicOps;
        this.arg$3 = object;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$encode$2(this.arg$2, this.arg$3, object);
    }
}

