// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;

public class DiscFragmentItem extends Item
{
    public DiscFragmentItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final TooltipDisplay tooltipDisplay, final Consumer<Component> tooltipAdder, final TooltipFlag flag) {
        tooltipAdder.accept(this.getDisplayName().withStyle(ChatFormatting.GRAY));
    }
    
    public MutableComponent getDisplayName() {
        return Component.translatable(super.descriptionId + ".desc");
    }
}
