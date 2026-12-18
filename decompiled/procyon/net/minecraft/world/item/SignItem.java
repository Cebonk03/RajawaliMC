// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;

public class SignItem extends StandingAndWallBlockItem
{
    public static BlockPos openSign;
    
    public SignItem(final Block standingBlock, final Block wallBlock, final Properties properties) {
        super(standingBlock, wallBlock, Direction.DOWN, properties);
    }
    
    public SignItem(final Properties properties, final Block standingBlock, final Block wallBlock, final Direction attachmentDirection) {
        super(standingBlock, wallBlock, attachmentDirection, properties);
    }
    
    @Override
    protected boolean updateCustomBlockEntityTag(final BlockPos pos, final Level level, final Player player, final ItemStack stack, final BlockState state) {
        final boolean flag = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        if (!level.isClientSide() && !flag && player != null) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final SignBlockEntity signBlockEntity) {
                final Block block = level.getBlockState(pos).getBlock();
                if (block instanceof final SignBlock signBlock) {
                    SignItem.openSign = pos;
                }
            }
        }
        return flag;
    }
}
