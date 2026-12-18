/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.equipment.trim;

import java.util.function.BiFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.equipment.trim.MaterialAssetGroup;
import net.minecraft.world.item.equipment.trim.TrimMaterial;

final class TrimMaterial$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String ejivqxSfpG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TrimMaterial$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new TrimMaterial((MaterialAssetGroup)object, (Component)object2);
    }
}

