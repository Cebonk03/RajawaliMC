// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import com.google.common.base.Preconditions;
import org.bukkit.entity.Entity;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.Material;
import org.bukkit.material.MaterialData;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.EnderMan;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Enderman;

public class CraftEnderman extends CraftMonster implements Enderman
{
    public CraftEnderman(final CraftServer server, final EnderMan entity) {
        super(server, entity);
    }
    
    @Override
    public EnderMan getHandle() {
        return (EnderMan)super.entity;
    }
    
    @Override
    public boolean teleportRandomly() {
        return this.getHandle().teleport();
    }
    
    @Override
    public MaterialData getCarriedMaterial() {
        final BlockState blockData = this.getHandle().getCarriedBlock();
        return (blockData == null) ? Material.AIR.getNewData((byte)0) : CraftMagicNumbers.getMaterial(blockData);
    }
    
    @Override
    public BlockData getCarriedBlock() {
        final BlockState blockData = this.getHandle().getCarriedBlock();
        return (blockData == null) ? null : CraftBlockData.fromData(blockData);
    }
    
    @Override
    public void setCarriedMaterial(final MaterialData data) {
        this.getHandle().setCarriedBlock(CraftMagicNumbers.getBlock(data));
    }
    
    @Override
    public void setCarriedBlock(final BlockData blockData) {
        this.getHandle().setCarriedBlock((blockData == null) ? null : ((CraftBlockData)blockData).getState());
    }
    
    @Override
    public boolean isScreaming() {
        return this.getHandle().isCreepy();
    }
    
    @Override
    public void setScreaming(final boolean screaming) {
        this.getHandle().setCreepy(screaming);
    }
    
    @Override
    public boolean hasBeenStaredAt() {
        return this.getHandle().hasBeenStaredAt();
    }
    
    @Override
    public void setHasBeenStaredAt(final boolean hasBeenStaredAt) {
        this.getHandle().setHasBeenStaredAt(hasBeenStaredAt);
    }
    
    @Override
    public boolean teleport() {
        return this.getHandle().teleport();
    }
    
    @Override
    public boolean teleportTowards(final Entity entity) {
        Preconditions.checkArgument(entity != null, (Object)"entity cannot be null");
        return this.getHandle().teleportTowards(((CraftEntity)entity).getHandle());
    }
}
