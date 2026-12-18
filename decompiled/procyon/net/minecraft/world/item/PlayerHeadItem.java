// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

public class PlayerHeadItem extends StandingAndWallBlockItem
{
    public PlayerHeadItem(final Block block, final Block wallBlock, final Properties properties) {
        super(block, wallBlock, Direction.DOWN, properties);
    }
    
    @Override
    public Component getName(final ItemStack stack) {
        final ResolvableProfile resolvableProfile = stack.get((DataComponentType<? extends ResolvableProfile>)DataComponents.PROFILE);
        return (resolvableProfile != null && resolvableProfile.name().isPresent()) ? Component.translatable(super.descriptionId + ".named", resolvableProfile.name().get()) : super.getName(stack);
    }
}
