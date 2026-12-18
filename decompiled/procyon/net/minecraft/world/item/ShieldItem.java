// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

public class ShieldItem extends Item
{
    public ShieldItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public Component getName(final ItemStack stack) {
        final DyeColor dyeColor = stack.get((DataComponentType<? extends DyeColor>)DataComponents.BASE_COLOR);
        return (dyeColor != null) ? Component.translatable(super.descriptionId + "." + dyeColor.getName()) : super.getName(stack);
    }
}
