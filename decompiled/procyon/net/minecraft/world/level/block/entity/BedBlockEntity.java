// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;

public class BedBlockEntity extends BlockEntity
{
    public final DyeColor color;
    
    public BedBlockEntity(final BlockPos pos, final BlockState blockState) {
        this(pos, blockState, ((BedBlock)blockState.getBlock()).getColor());
    }
    
    public BedBlockEntity(final BlockPos pos, final BlockState blockState, final DyeColor color) {
        super(BlockEntityType.BED, pos, blockState);
        this.color = color;
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    public DyeColor getColor() {
        return this.color;
    }
}
