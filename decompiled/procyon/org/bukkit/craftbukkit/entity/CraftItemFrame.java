// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import org.bukkit.Rotation;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.BlockFace;
import net.minecraft.world.entity.decoration.HangingEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ItemFrame;

public class CraftItemFrame extends CraftHanging implements ItemFrame
{
    public CraftItemFrame(final CraftServer server, final net.minecraft.world.entity.decoration.ItemFrame entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.decoration.ItemFrame getHandle() {
        return (net.minecraft.world.entity.decoration.ItemFrame)super.entity;
    }
    
    @Override
    public boolean setFacingDirection(final BlockFace face, final boolean force) {
        final HangingEntity hanging = this.getHandle();
        final Direction oldDir = hanging.getDirection();
        final Direction newDir = CraftBlock.blockFaceToNotch(face);
        Preconditions.checkArgument(newDir != null, "%s is not a valid facing direction", face);
        this.getHandle().setDirection(newDir);
        if (!force && !this.getHandle().generation && !hanging.survives()) {
            hanging.setDirection(oldDir);
            return false;
        }
        this.update();
        return true;
    }
    
    @Override
    protected void update() {
        super.update();
        if (!this.getHandle().generation) {
            this.getHandle().level().updateNeighbourForOutputSignal(this.getHandle().getPos(), Blocks.AIR);
        }
    }
    
    @Override
    public void setItem(final ItemStack item) {
        this.setItem(item, true);
    }
    
    @Override
    public void setItem(final ItemStack item, final boolean playSound) {
        this.getHandle().setItem(CraftItemStack.asNMSCopy(item), !this.getHandle().generation, !this.getHandle().generation && playSound);
    }
    
    @Override
    public ItemStack getItem() {
        return CraftItemStack.asBukkitCopy(this.getHandle().getItem());
    }
    
    @Override
    public float getItemDropChance() {
        return this.getHandle().dropChance;
    }
    
    @Override
    public void setItemDropChance(final float chance) {
        Preconditions.checkArgument(0.0 <= chance && chance <= 1.0, "Chance (%s) outside range [0, 1]", (Object)chance);
        this.getHandle().dropChance = chance;
    }
    
    @Override
    public Rotation getRotation() {
        return this.toBukkitRotation(this.getHandle().getRotation());
    }
    
    Rotation toBukkitRotation(final int value) {
        switch (value) {
            case 0: {
                return Rotation.NONE;
            }
            case 1: {
                return Rotation.CLOCKWISE_45;
            }
            case 2: {
                return Rotation.CLOCKWISE;
            }
            case 3: {
                return Rotation.CLOCKWISE_135;
            }
            case 4: {
                return Rotation.FLIPPED;
            }
            case 5: {
                return Rotation.FLIPPED_45;
            }
            case 6: {
                return Rotation.COUNTER_CLOCKWISE;
            }
            case 7: {
                return Rotation.COUNTER_CLOCKWISE_45;
            }
            default: {
                throw new AssertionError("Unknown rotation " + value + " for " + String.valueOf(this.getHandle()));
            }
        }
    }
    
    @Override
    public void setRotation(final Rotation rotation) {
        Preconditions.checkArgument(rotation != null, (Object)"Rotation cannot be null");
        this.getHandle().setRotation(toInteger(rotation));
    }
    
    static int toInteger(final Rotation rotation) {
        switch (rotation) {
            case NONE: {
                return 0;
            }
            case CLOCKWISE_45: {
                return 1;
            }
            case CLOCKWISE: {
                return 2;
            }
            case CLOCKWISE_135: {
                return 3;
            }
            case FLIPPED: {
                return 4;
            }
            case FLIPPED_45: {
                return 5;
            }
            case COUNTER_CLOCKWISE: {
                return 6;
            }
            case COUNTER_CLOCKWISE_45: {
                return 7;
            }
            default: {
                throw new IllegalArgumentException(String.valueOf(rotation) + " is not applicable to an ItemFrame");
            }
        }
    }
    
    @Override
    public boolean isVisible() {
        return !this.getHandle().isInvisible();
    }
    
    @Override
    public void setVisible(final boolean visible) {
        this.getHandle().setInvisible(!visible);
    }
    
    @Override
    public boolean isFixed() {
        return this.getHandle().fixed;
    }
    
    @Override
    public void setFixed(final boolean fixed) {
        this.getHandle().fixed = fixed;
    }
}
