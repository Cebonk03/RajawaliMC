/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.variant;

import java.util.function.BiFunction;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.variant.ModelAndTexture;

final class ModelAndTexture$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String WXRLaGsTFW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ModelAndTexture$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ModelAndTexture<Object>(object, (ClientAsset.ResourceTexture)object2);
    }
}

