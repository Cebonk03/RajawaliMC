// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

public class PlaceOnWaterBlockItem extends BlockItem
{
    public PlaceOnWaterBlockItem(final Block block, final Properties properties) {
        super(block, properties);
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        return InteractionResult.PASS;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final BlockHitResult playerPovHitResult = Item.getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        final BlockHitResult blockHitResult = playerPovHitResult.withPosition(playerPovHitResult.getBlockPos().above());
        return super.useOn(new UseOnContext(player, hand, blockHitResult));
    }
}
