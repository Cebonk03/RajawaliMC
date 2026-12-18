/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.inventory.tooltip;

import io.papermc.paper.inventory.tooltip.TooltipContext;
import org.jspecify.annotations.NullMarked;

@NullMarked
record TooltipContextImpl(boolean isAdvanced, boolean isCreative) implements TooltipContext
{
    private static transient /* synthetic */ String aqErPpAcZa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public TooltipContext asCreative() {
        return new TooltipContextImpl(this.isAdvanced, true);
    }

    @Override
    public TooltipContext asAdvanced() {
        return new TooltipContextImpl(true, this.isCreative);
    }
}

