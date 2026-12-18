// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.Container;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public class EnderChestBlockEntity extends BlockEntity implements LidBlockEntity
{
    private final ChestLidController chestLidController;
    public final ContainerOpenersCounter openersCounter;
    
    public EnderChestBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.ENDER_CHEST, pos, blockState);
        this.chestLidController = new ChestLidController();
        this.openersCounter = new ContainerOpenersCounter() {
            @Override
            protected void onOpen(final Level level, final BlockPos pos, final BlockState state) {
                level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.ENDER_CHEST_OPEN, SoundSource.BLOCKS, 0.5f, level.random.nextFloat() * 0.1f + 0.9f);
            }
            
            @Override
            protected void onClose(final Level level, final BlockPos pos, final BlockState state) {
                level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.ENDER_CHEST_CLOSE, SoundSource.BLOCKS, 0.5f, level.random.nextFloat() * 0.1f + 0.9f);
            }
            
            @Override
            protected void openerCountChanged(final Level level, final BlockPos pos, final BlockState state, final int count, final int openCount) {
                level.blockEvent(EnderChestBlockEntity.this.worldPosition, Blocks.ENDER_CHEST, 1, openCount);
            }
            
            @Override
            public boolean isOwnContainer(final Player player) {
                return player.getEnderChestInventory().isActiveChest(EnderChestBlockEntity.this);
            }
        };
    }
    
    public static void lidAnimateTick(final Level level, final BlockPos pos, final BlockState state, final EnderChestBlockEntity blockEntity) {
        blockEntity.chestLidController.tickLid();
    }
    
    @Override
    public boolean triggerEvent(final int id, final int type) {
        if (id == 1) {
            this.chestLidController.shouldBeOpen(type > 0);
            return true;
        }
        return super.triggerEvent(id, type);
    }
    
    public void startOpen(final ContainerUser containerUser) {
        if (!super.remove && !containerUser.getLivingEntity().isSpectator()) {
            this.openersCounter.incrementOpeners(containerUser.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState(), containerUser.getContainerInteractionRange());
        }
    }
    
    public void stopOpen(final ContainerUser containerUser) {
        if (!super.remove && !containerUser.getLivingEntity().isSpectator()) {
            this.openersCounter.decrementOpeners(containerUser.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }
    
    public boolean stillValid(final Player player) {
        return Container.stillValidBlockEntity(this, player);
    }
    
    public void recheckOpen() {
        if (!super.remove) {
            this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }
    
    @Override
    public float getOpenNess(final float partialTick) {
        return this.chestLidController.getOpenness(partialTick);
    }
}
