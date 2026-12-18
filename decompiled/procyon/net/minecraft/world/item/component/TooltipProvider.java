// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;

public interface TooltipProvider
{
    void addToTooltip(final Item.TooltipContext p0, final Consumer<Component> p1, final TooltipFlag p2, final DataComponentGetter p3);
}
