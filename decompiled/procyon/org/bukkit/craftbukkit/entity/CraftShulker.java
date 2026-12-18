// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.BlockFace;
import com.google.common.base.Preconditions;
import org.bukkit.DyeColor;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Shulker;

public class CraftShulker extends CraftGolem implements Shulker, CraftEnemy
{
    public CraftShulker(final CraftServer server, final net.minecraft.world.entity.monster.Shulker entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Shulker getHandle() {
        return (net.minecraft.world.entity.monster.Shulker)super.entity;
    }
    
    @Override
    public DyeColor getColor() {
        return DyeColor.getByWoolData(this.getHandle().getEntityData().get(net.minecraft.world.entity.monster.Shulker.DATA_COLOR_ID));
    }
    
    @Override
    public void setColor(final DyeColor color) {
        this.getHandle().getEntityData().set(net.minecraft.world.entity.monster.Shulker.DATA_COLOR_ID, (byte)((color == null) ? 16 : color.getWoolData()));
    }
    
    @Override
    public float getPeek() {
        return this.getHandle().getRawPeekAmount() / 100.0f;
    }
    
    @Override
    public void setPeek(final float value) {
        Preconditions.checkArgument(value >= 0.0f && value <= 1.0f, (Object)"value needs to be in between or equal to 0 and 1");
        this.getHandle().setRawPeekAmount((int)(value * 100.0f));
    }
    
    @Override
    public BlockFace getAttachedFace() {
        return CraftBlock.notchToBlockFace(this.getHandle().getAttachFace());
    }
    
    @Override
    public void setAttachedFace(final BlockFace face) {
        Preconditions.checkNotNull(face, (Object)"face cannot be null");
        Preconditions.checkArgument(face.isCartesian(), "%s is not a valid block face to attach a shulker to, a cartesian block face is expected", face);
        this.getHandle().setAttachFace(CraftBlock.blockFaceToNotch(face));
    }
}
