/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import net.minecraft.world.level.ClipContext;
import org.bukkit.FluidCollisionMode;

public final class CraftFluidCollisionMode {
    private static transient /* synthetic */ String rMASXszGWQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftFluidCollisionMode() {
    }

    public static ClipContext.Fluid toFluid(FluidCollisionMode fluidCollisionMode) {
        if (fluidCollisionMode == null) {
            return null;
        }
        return switch (fluidCollisionMode) {
            default -> throw new MatchException(null, null);
            case FluidCollisionMode.ALWAYS -> ClipContext.Fluid.ANY;
            case FluidCollisionMode.SOURCE_ONLY -> ClipContext.Fluid.SOURCE_ONLY;
            case FluidCollisionMode.NEVER -> ClipContext.Fluid.NONE;
        };
    }
}

