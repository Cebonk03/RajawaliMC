// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import org.bukkit.block.BlockFace;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.CraftArt;
import org.bukkit.Art;
import net.minecraft.world.entity.decoration.HangingEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Painting;

public class CraftPainting extends CraftHanging implements Painting
{
    public CraftPainting(final CraftServer server, final net.minecraft.world.entity.decoration.painting.Painting entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.decoration.painting.Painting getHandle() {
        return (net.minecraft.world.entity.decoration.painting.Painting)super.entity;
    }
    
    @Override
    public Art getArt() {
        return CraftArt.minecraftHolderToBukkit(this.getHandle().getVariant());
    }
    
    @Override
    public boolean setArt(final Art art) {
        return this.setArt(art, false);
    }
    
    @Override
    public boolean setArt(final Art art, final boolean force) {
        final net.minecraft.world.entity.decoration.painting.Painting painting = this.getHandle();
        final net.minecraft.core.Holder<PaintingVariant> oldArt = painting.getVariant();
        painting.setVariant(CraftArt.bukkitToMinecraftHolder(art));
        painting.setDirection(painting.getDirection());
        if (!force && !this.getHandle().generation && !painting.survives()) {
            painting.setVariant(oldArt);
            painting.setDirection(painting.getDirection());
            return false;
        }
        return true;
    }
    
    @Override
    public boolean setFacingDirection(final BlockFace face, final boolean force) {
        if (super.setFacingDirection(face, force)) {
            this.update();
            return true;
        }
        return false;
    }
}
