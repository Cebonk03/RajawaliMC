// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.entity.projectile.Projectile;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.Iterator;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.phys.AABB;
import com.google.common.collect.ImmutableList;
import java.util.List;
import com.google.common.collect.Iterables;
import org.bukkit.block.Block;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.AbstractArrow;

public abstract class CraftAbstractArrow extends AbstractProjectile implements AbstractArrow
{
    public CraftAbstractArrow(final CraftServer server, final net.minecraft.world.entity.projectile.arrow.AbstractArrow entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.arrow.AbstractArrow getHandle() {
        return (net.minecraft.world.entity.projectile.arrow.AbstractArrow)super.entity;
    }
    
    @Override
    public void setKnockbackStrength(final int knockbackStrength) {
    }
    
    @Override
    public int getKnockbackStrength() {
        return 0;
    }
    
    @Override
    public double getDamage() {
        return this.getHandle().baseDamage;
    }
    
    @Override
    public void setDamage(final double damage) {
        Preconditions.checkArgument(damage >= 0.0, "Damage value (%s) must be positive", (Object)damage);
        this.getHandle().setBaseDamage(damage);
    }
    
    @Override
    public int getPierceLevel() {
        return this.getHandle().getPierceLevel();
    }
    
    @Override
    public void setPierceLevel(final int pierceLevel) {
        Preconditions.checkArgument(0 <= pierceLevel && pierceLevel <= 127, "Pierce level (%s) out of range, expected 0 < level < 127", pierceLevel);
        this.getHandle().setPierceLevel((byte)pierceLevel);
    }
    
    @Override
    public boolean isCritical() {
        return this.getHandle().isCritArrow();
    }
    
    @Override
    public void setCritical(final boolean critical) {
        this.getHandle().setCritArrow(critical);
    }
    
    @Override
    public boolean isInBlock() {
        return this.getHandle().isInGround();
    }
    
    @Override
    public Block getAttachedBlock() {
        return Iterables.getFirst(this.getAttachedBlocks(), (Block)null);
    }
    
    @Override
    public List<Block> getAttachedBlocks() {
        if (!this.isInBlock()) {
            return (List<Block>)ImmutableList.of();
        }
        return (List<Block>)ImmutableList.copyOf((Iterator<?>)new BlockCollisions<Object>((CollisionGetter)this.getHandle().level(), (net.minecraft.world.entity.Entity)null, new AABB(this.getHandle().position(), this.getHandle().position()).inflate(0.06), false, (mutableBlockPos, voxelShape) -> CraftBlock.at(this.getHandle().level(), mutableBlockPos)));
    }
    
    @Override
    public PickupStatus getPickupStatus() {
        return PickupStatus.values()[this.getHandle().pickup.ordinal()];
    }
    
    @Override
    public void setPickupStatus(final PickupStatus status) {
        Preconditions.checkArgument(status != null, (Object)"PickupStatus cannot be null");
        this.getHandle().pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.byOrdinal(status.ordinal());
    }
    
    @Override
    public void setTicksLived(final int value) {
        super.setTicksLived(value);
        this.getHandle().life = value;
    }
    
    @Override
    public boolean isShotFromCrossbow() {
        final ItemStack firedFromWeapon = this.getHandle().getWeaponItem();
        return firedFromWeapon != null && firedFromWeapon.is(Items.CROSSBOW);
    }
    
    @Override
    public void setShotFromCrossbow(final boolean shotFromCrossbow) {
    }
    
    @Override
    public org.bukkit.inventory.ItemStack getItem() {
        return CraftItemStack.asBukkitCopy(this.getHandle().pickupItemStack);
    }
    
    @Override
    public void setItem(final org.bukkit.inventory.ItemStack item) {
        Preconditions.checkArgument(item != null, (Object)"ItemStack cannot be null");
        this.getHandle().pickupItemStack = CraftItemStack.asNMSCopy(item);
    }
    
    @Override
    public org.bukkit.inventory.ItemStack getWeapon() {
        if (this.getHandle().getWeaponItem() == null) {
            return null;
        }
        return CraftItemStack.asBukkitCopy(this.getHandle().getWeaponItem());
    }
    
    @Override
    public void setWeapon(final org.bukkit.inventory.ItemStack item) {
        Preconditions.checkArgument(item != null, (Object)"ItemStack cannot be null");
        this.getHandle().firedFromWeapon = CraftItemStack.asNMSCopy(item);
    }
    
    @Override
    public CraftItemStack getItemStack() {
        return CraftItemStack.asCraftMirror(this.getHandle().getPickupItem());
    }
    
    @Override
    public void setItemStack(final org.bukkit.inventory.ItemStack stack) {
        Preconditions.checkArgument(stack != null, (Object)"ItemStack cannot be null");
        this.getHandle().setPickupItemStack(CraftItemStack.asNMSCopy(stack));
    }
    
    @Override
    public void setLifetimeTicks(final int ticks) {
        this.getHandle().life = ticks;
    }
    
    @Override
    public int getLifetimeTicks() {
        return this.getHandle().life;
    }
    
    @Override
    public Sound getHitSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getHitGroundSoundEvent());
    }
    
    @Override
    public void setHitSound(final Sound sound) {
        this.getHandle().setSoundEvent(CraftSound.bukkitToMinecraft(sound));
    }
    
    @Override
    public void setNoPhysics(final boolean noPhysics) {
        this.getHandle().setNoPhysics(noPhysics);
    }
    
    @Override
    public void setShooter(final ProjectileSource shooter, final boolean resetPickupStatus) {
        if (shooter instanceof final CraftEntity craftEntity) {
            this.getHandle().setOwner(craftEntity.getHandle(), resetPickupStatus);
        }
        else {
            this.getHandle().setOwner(null, resetPickupStatus);
        }
        this.getHandle().projectileSource = shooter;
    }
}
