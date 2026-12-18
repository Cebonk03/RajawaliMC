/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.material;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

final class Fluid$$Lambda
implements StateDefinition.Factory {
    private static transient /* synthetic */ String FaZDAzLFll = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Fluid$$Lambda() {
    }

    public Object create(Object object, Reference2ObjectArrayMap reference2ObjectArrayMap, MapCodec mapCodec) {
        return new FluidState((Fluid)object, reference2ObjectArrayMap, mapCodec);
    }
}

