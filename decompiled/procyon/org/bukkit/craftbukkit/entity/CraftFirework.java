// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.UUID;
import com.google.common.base.Preconditions;
import java.util.OptionalInt;
import org.bukkit.entity.LivingEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemType;
import net.minecraft.world.item.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.bukkit.craftbukkit.CraftServer;
import java.util.Random;
import org.bukkit.entity.Firework;

public class CraftFirework extends CraftProjectile implements Firework
{
    private final Random random;
    
    public CraftFirework(final CraftServer server, final FireworkRocketEntity entity) {
        super(server, entity);
        this.random = new Random();
    }
    
    @Override
    public FireworkRocketEntity getHandle() {
        return (FireworkRocketEntity)super.entity;
    }
    
    @Override
    public FireworkMeta getFireworkMeta() {
        return (FireworkMeta)CraftItemStack.getItemMeta(this.getHandle().getEntityData().get(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM), ItemType.FIREWORK_ROCKET);
    }
    
    @Override
    public void setFireworkMeta(final FireworkMeta meta) {
        this.applyFireworkEffect(meta);
        this.getHandle().lifetime = 10 * (1 + meta.getPower()) + this.random.nextInt(6) + this.random.nextInt(7);
        this.getHandle().getEntityData().markDirty(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM);
    }
    
    @Override
    public boolean setAttachedTo(final LivingEntity entity) {
        if (this.isDetonated()) {
            return false;
        }
        this.getHandle().attachedToEntity = ((entity != null) ? ((CraftLivingEntity)entity).getHandle() : null);
        this.getHandle().getEntityData().set(FireworkRocketEntity.DATA_ATTACHED_TO_TARGET, (entity != null) ? OptionalInt.of(entity.getEntityId()) : OptionalInt.empty());
        return true;
    }
    
    @Override
    public LivingEntity getAttachedTo() {
        final net.minecraft.world.entity.LivingEntity entity = this.getHandle().attachedToEntity;
        return (entity != null) ? ((LivingEntity)entity.getBukkitEntity()) : null;
    }
    
    @Override
    public boolean setLife(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"ticks must be greater than or equal to 0");
        if (this.isDetonated()) {
            return false;
        }
        this.getHandle().life = ticks;
        return true;
    }
    
    @Override
    public int getLife() {
        return this.getHandle().life;
    }
    
    @Override
    public boolean setMaxLife(final int ticks) {
        Preconditions.checkArgument(ticks > 0, (Object)"ticks must be greater than 0");
        if (this.isDetonated()) {
            return false;
        }
        this.getHandle().lifetime = ticks;
        return true;
    }
    
    @Override
    public int getMaxLife() {
        return this.getHandle().lifetime;
    }
    
    @Override
    public void detonate() {
        this.setLife(this.getMaxLife() + 1);
    }
    
    @Override
    public boolean isDetonated() {
        return this.getHandle().life > this.getHandle().lifetime;
    }
    
    @Override
    public boolean isShotAtAngle() {
        return this.getHandle().isShotAtAngle();
    }
    
    @Override
    public void setShotAtAngle(final boolean shotAtAngle) {
        this.getHandle().getEntityData().set(FireworkRocketEntity.DATA_SHOT_AT_ANGLE, shotAtAngle);
    }
    
    @Override
    public UUID getSpawningEntity() {
        return this.getHandle().spawningEntity;
    }
    
    @Override
    public org.bukkit.inventory.ItemStack getItem() {
        return CraftItemStack.asBukkitCopy(this.getHandle().getItem());
    }
    
    @Override
    public void setItem(final org.bukkit.inventory.ItemStack itemStack) {
        final FireworkMeta meta = this.getFireworkMeta();
        final ItemStack nmsItem = (itemStack == null) ? FireworkRocketEntity.getDefaultItem() : CraftItemStack.asNMSCopy(itemStack);
        this.getHandle().getEntityData().set(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM, nmsItem);
        this.applyFireworkEffect(meta);
    }
    
    @Override
    public int getTicksFlown() {
        return this.getHandle().life;
    }
    
    @Override
    public void setTicksFlown(final int ticks) {
        this.getHandle().life = ticks;
    }
    
    @Override
    public int getTicksToDetonate() {
        return this.getHandle().lifetime;
    }
    
    @Override
    public void setTicksToDetonate(final int ticks) {
        this.getHandle().lifetime = ticks;
    }
    
    void applyFireworkEffect(final FireworkMeta meta) {
        final ItemStack item = this.getHandle().getItem();
        CraftItemStack.applyMetaToItem(item, meta);
        this.getHandle().getEntityData().set(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM, item);
    }
}
