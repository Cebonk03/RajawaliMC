/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.world.item.crafting.ShapedRecipe;

final class ShapedRecipe$Serializer$$Lambda
implements StreamDecoder {
    private static transient /* synthetic */ String kcuyCkdfQh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ShapedRecipe$Serializer$$Lambda() {
    }

    public Object decode(Object object) {
        return ShapedRecipe.Serializer.fromNetwork((RegistryFriendlyByteBuf)object);
    }
}

