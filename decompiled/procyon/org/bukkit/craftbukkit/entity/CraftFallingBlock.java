// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.world.level.block.state.BlockState;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import org.bukkit.Material;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.FallingBlock;

public class CraftFallingBlock extends CraftEntity implements FallingBlock
{
    public CraftFallingBlock(final CraftServer server, final FallingBlockEntity entity) {
        super(server, entity);
    }
    
    @Override
    public FallingBlockEntity getHandle() {
        return (FallingBlockEntity)super.entity;
    }
    
    @Override
    public Material getMaterial() {
        return this.getBlockData().getMaterial();
    }
    
    @Override
    public BlockData getBlockData() {
        return CraftBlockData.fromData(this.getHandle().getBlockState());
    }
    
    @Override
    public void setBlockData(final BlockData blockData) {
        Preconditions.checkArgument(blockData != null, (Object)"blockData");
        final BlockState oldState = this.getHandle().blockState;
        final BlockState newState = ((CraftBlockData)blockData).getState();
        this.getHandle().blockState = newState;
        this.getHandle().blockData = null;
        if (oldState != newState) {
            this.update();
        }
    }
    
    @Override
    public org.bukkit.block.BlockState getBlockState() {
        return CraftBlockStates.getBlockState(this.getHandle().blockState, this.getHandle().blockData);
    }
    
    @Override
    public void setBlockState(final org.bukkit.block.BlockState blockState) {
        Preconditions.checkArgument(blockState != null, (Object)"blockState");
        this.setBlockData(blockState.getBlockData());
        if (blockState instanceof CraftBlockEntityState) {
            final CraftBlockEntityState<?> blockEntitySnapshot = (CraftBlockEntityState<?>)blockState;
            this.getHandle().blockData = blockEntitySnapshot.getSnapshotNBT();
        }
    }
    
    @Override
    public boolean getDropItem() {
        return this.getHandle().dropItem;
    }
    
    @Override
    public void setDropItem(final boolean drop) {
        this.getHandle().dropItem = drop;
    }
    
    @Override
    public boolean getCancelDrop() {
        return this.getHandle().cancelDrop;
    }
    
    @Override
    public void setCancelDrop(final boolean cancelDrop) {
        this.getHandle().cancelDrop = cancelDrop;
    }
    
    @Override
    public boolean canHurtEntities() {
        return this.getHandle().hurtEntities;
    }
    
    @Override
    public void setHurtEntities(final boolean hurtEntities) {
        this.getHandle().hurtEntities = hurtEntities;
    }
    
    @Override
    public void setTicksLived(final int value) {
        super.setTicksLived(value);
        this.getHandle().time = value;
    }
    
    @Override
    public float getDamagePerBlock() {
        return this.getHandle().fallDamagePerDistance;
    }
    
    @Override
    public void setDamagePerBlock(final float damage) {
        Preconditions.checkArgument(damage >= 0.0, "damage must be >= 0.0, given %s", (Object)damage);
        this.getHandle().fallDamagePerDistance = damage;
        if (damage > 0.0) {
            this.setHurtEntities(true);
        }
    }
    
    @Override
    public int getMaxDamage() {
        return this.getHandle().fallDamageMax;
    }
    
    @Override
    public void setMaxDamage(final int damage) {
        Preconditions.checkArgument(damage >= 0, "damage must be >= 0, given %s", damage);
        this.getHandle().fallDamageMax = damage;
        if (damage > 0) {
            this.setHurtEntities(true);
        }
    }
    
    @Override
    public boolean doesAutoExpire() {
        return this.getHandle().autoExpire;
    }
    
    @Override
    public void shouldAutoExpire(final boolean autoExpires) {
        this.getHandle().autoExpire = autoExpires;
    }
}
