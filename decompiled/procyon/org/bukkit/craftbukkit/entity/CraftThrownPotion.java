// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import java.util.Iterator;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import com.google.common.collect.ImmutableList;
import org.bukkit.potion.PotionEffect;
import java.util.Collection;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ThrownPotion;

public abstract class CraftThrownPotion extends CraftThrowableProjectile implements ThrownPotion
{
    protected CraftThrownPotion(final CraftServer server, final AbstractThrownPotion entity) {
        super(server, entity);
    }
    
    @Override
    public AbstractThrownPotion getHandle() {
        return (AbstractThrownPotion)super.entity;
    }
    
    @Override
    public Collection<PotionEffect> getEffects() {
        final ImmutableList.Builder<PotionEffect> builder = ImmutableList.builder();
        for (final MobEffectInstance effect : this.getHandle().getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) {
            builder.add(CraftPotionUtil.toBukkit(effect));
        }
        return builder.build();
    }
    
    @Override
    public ItemStack getItem() {
        return CraftItemStack.asBukkitCopy(this.getHandle().getItem());
    }
    
    @Override
    public void setPotionMeta(final PotionMeta meta) {
        final net.minecraft.world.item.ItemStack item = this.getHandle().getItem();
        CraftItemStack.applyMetaToItem(item, meta);
        this.getHandle().setItem(item);
    }
    
    @Override
    public void splash() {
        this.getHandle().splash(null);
    }
}
