// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.block.data.CraftBlockData;
import com.google.common.base.Preconditions;
import org.bukkit.block.data.BlockData;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.TNTPrimed;

public class CraftTNTPrimed extends CraftEntity implements TNTPrimed
{
    public CraftTNTPrimed(final CraftServer server, final PrimedTnt entity) {
        super(server, entity);
    }
    
    @Override
    public PrimedTnt getHandle() {
        return (PrimedTnt)super.entity;
    }
    
    @Override
    public float getYield() {
        return this.getHandle().explosionPower;
    }
    
    @Override
    public boolean isIncendiary() {
        return this.getHandle().isIncendiary;
    }
    
    @Override
    public void setIsIncendiary(final boolean isIncendiary) {
        this.getHandle().isIncendiary = isIncendiary;
    }
    
    @Override
    public void setYield(final float yield) {
        this.getHandle().explosionPower = yield;
    }
    
    @Override
    public int getFuseTicks() {
        return this.getHandle().getFuse();
    }
    
    @Override
    public void setFuseTicks(final int fuseTicks) {
        this.getHandle().setFuse(fuseTicks);
    }
    
    @Override
    public Entity getSource() {
        final LivingEntity source = this.getHandle().getOwner();
        return (source != null) ? source.getBukkitEntity() : null;
    }
    
    @Override
    public void setSource(final Entity source) {
        if (source instanceof org.bukkit.entity.LivingEntity) {
            this.getHandle().owner = EntityReference.of(((CraftLivingEntity)source).getHandle());
        }
        else {
            this.getHandle().owner = null;
        }
    }
    
    @Override
    public void setBlockData(final BlockData data) {
        Preconditions.checkArgument(data != null, (Object)"The visual block data of this tnt cannot be null. To reset it just set to the TNT default block data");
        this.getHandle().setBlockState(((CraftBlockData)data).getState());
    }
    
    @Override
    public BlockData getBlockData() {
        return CraftBlockData.fromData(this.getHandle().getBlockState());
    }
}
