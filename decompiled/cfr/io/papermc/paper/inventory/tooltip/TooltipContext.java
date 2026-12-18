/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.inventory.tooltip;

import io.papermc.paper.inventory.tooltip.TooltipContextImpl;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface TooltipContext {
    @Contract(value="_, _ -> new")
    public static TooltipContext create(boolean advanced, boolean creative) {
        return new TooltipContextImpl(advanced, creative);
    }

    @Contract(value="-> new")
    public static TooltipContext create() {
        return new TooltipContextImpl(false, false);
    }

    public boolean isAdvanced();

    public boolean isCreative();

    @Contract(value="-> new")
    public TooltipContext asAdvanced();

    @Contract(value="-> new")
    public TooltipContext asCreative();
}

