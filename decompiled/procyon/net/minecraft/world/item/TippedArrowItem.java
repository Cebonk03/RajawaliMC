// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.component.DataComponents;

public class TippedArrowItem extends ArrowItem
{
    public TippedArrowItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public ItemStack getDefaultInstance() {
        final ItemStack itemStack = super.getDefaultInstance();
        itemStack.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.POISON));
        return itemStack;
    }
    
    @Override
    public Component getName(final ItemStack stack) {
        final PotionContents potionContents = stack.get((DataComponentType<? extends PotionContents>)DataComponents.POTION_CONTENTS);
        return (potionContents != null) ? potionContents.getName(super.descriptionId + ".effect.") : super.getName(stack);
    }
}
