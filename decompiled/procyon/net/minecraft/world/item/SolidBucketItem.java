// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.sounds.SoundSource;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.sounds.SoundEvent;

public class SolidBucketItem extends BlockItem implements DispensibleContainerItem
{
    private final SoundEvent placeSound;
    
    public SolidBucketItem(final Block block, final SoundEvent placeSound, final Properties properties) {
        super(block, properties);
        this.placeSound = placeSound;
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final InteractionResult interactionResult = super.useOn(context);
        final Player player = context.getPlayer();
        if (interactionResult.consumesAction() && player != null) {
            player.setItemInHand(context.getHand(), BucketItem.getEmptySuccessItem(context.getItemInHand(), player));
        }
        return interactionResult;
    }
    
    @Override
    protected SoundEvent getPlaceSound(final BlockState state) {
        return this.placeSound;
    }
    
    @Override
    public boolean emptyContents(final LivingEntity entity, final Level level, final BlockPos pos, final BlockHitResult hitResult) {
        if (level.isInWorldBounds(pos) && level.isEmptyBlock(pos)) {
            if (!level.isClientSide()) {
                level.setBlock(pos, this.getBlock().defaultBlockState(), 3);
            }
            level.gameEvent(entity, GameEvent.FLUID_PLACE, pos);
            level.playSound(entity, pos, this.placeSound, SoundSource.BLOCKS, 1.0f, 1.0f);
            return true;
        }
        return false;
    }
}
