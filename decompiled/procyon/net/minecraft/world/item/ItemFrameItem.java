// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.EntityType;

public class ItemFrameItem extends HangingEntityItem
{
    public ItemFrameItem(final EntityType<? extends HangingEntity> type, final Properties properties) {
        super(type, properties);
    }
    
    @Override
    protected boolean mayPlace(final Player player, final Direction direction, final ItemStack stack, final BlockPos pos) {
        return !player.level().isOutsideBuildHeight(pos) && player.mayUseItemAt(pos, direction, stack);
    }
}
