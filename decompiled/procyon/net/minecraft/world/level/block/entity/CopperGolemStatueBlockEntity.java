// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public class CopperGolemStatueBlockEntity extends BlockEntity
{
    public CopperGolemStatueBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.COPPER_GOLEM_STATUE, pos, blockState);
    }
    
    public void createStatue(final CopperGolem copperGolem) {
        this.setComponents(DataComponentMap.builder().addAll(this.components()).set(DataComponents.CUSTOM_NAME, copperGolem.getCustomName()).build());
        super.setChanged();
    }
    
    public CopperGolem removeStatue(final BlockState state) {
        final CopperGolem copperGolem = EntityType.COPPER_GOLEM.create(super.level, EntitySpawnReason.TRIGGERED);
        if (copperGolem != null) {
            copperGolem.setCustomName(this.components().get((DataComponentType<? extends Component>)DataComponents.CUSTOM_NAME));
            return this.initCopperGolem(state, copperGolem);
        }
        return null;
    }
    
    private CopperGolem initCopperGolem(final BlockState state, final CopperGolem copperGolem) {
        final BlockPos blockPos = this.getBlockPos();
        copperGolem.snapTo(blockPos.getCenter().x, blockPos.getY(), blockPos.getCenter().z, state.getValue(CopperGolemStatueBlock.FACING).toYRot(), 0.0f);
        copperGolem.yHeadRot = copperGolem.getYRot();
        copperGolem.yBodyRot = copperGolem.getYRot();
        copperGolem.playSpawnSound();
        return copperGolem;
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    public ItemStack getItem(final ItemStack stack, final CopperGolemStatueBlock.Pose pose) {
        stack.applyComponents(this.collectComponents());
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(CopperGolemStatueBlock.POSE, pose));
        return stack;
    }
}
