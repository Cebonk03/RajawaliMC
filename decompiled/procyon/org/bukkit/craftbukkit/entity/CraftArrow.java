// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import org.bukkit.Color;
import net.minecraft.world.item.alchemy.Potion;
import java.util.function.Function;
import java.util.Optional;
import org.bukkit.craftbukkit.potion.CraftPotionType;
import org.bukkit.potion.PotionType;
import org.bukkit.potion.PotionData;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.potion.PotionEffectType;
import java.util.Iterator;
import net.minecraft.world.effect.MobEffectInstance;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.item.alchemy.PotionContents;
import java.util.List;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.potion.PotionEffect;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Arrow;

public class CraftArrow extends CraftAbstractArrow implements Arrow
{
    public CraftArrow(final CraftServer server, final net.minecraft.world.entity.projectile.arrow.Arrow entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.arrow.Arrow getHandle() {
        return (net.minecraft.world.entity.projectile.arrow.Arrow)super.entity;
    }
    
    @Override
    public boolean addCustomEffect(final PotionEffect effect, final boolean override) {
        if (this.hasCustomEffect(effect.getType())) {
            if (!override) {
                return false;
            }
            this.removeCustomEffect(effect.getType());
        }
        this.getHandle().addEffect(CraftPotionUtil.fromBukkit(effect));
        return true;
    }
    
    @Override
    public void clearCustomEffects() {
        final PotionContents old = this.getHandle().getPotionContents();
        this.getHandle().setPotionContents(new PotionContents(old.potion(), old.customColor(), List.of(), old.customName()));
    }
    
    @Override
    public List<PotionEffect> getCustomEffects() {
        final ImmutableList.Builder<PotionEffect> builder = ImmutableList.builder();
        for (final MobEffectInstance effect : this.getHandle().getPotionContents().customEffects()) {
            builder.add(CraftPotionUtil.toBukkit(effect));
        }
        return builder.build();
    }
    
    @Override
    public boolean hasCustomEffect(final PotionEffectType type) {
        for (final MobEffectInstance effect : this.getHandle().getPotionContents().customEffects()) {
            if (CraftPotionUtil.equals(effect.getEffect(), type)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean hasCustomEffects() {
        return !this.getHandle().getPotionContents().customEffects().isEmpty();
    }
    
    @Override
    public boolean removeCustomEffect(final PotionEffectType effect) {
        if (!this.hasCustomEffect(effect)) {
            return false;
        }
        final net.minecraft.core.Holder<MobEffect> minecraft = CraftPotionEffectType.bukkitToMinecraftHolder(effect);
        final PotionContents old = this.getHandle().getPotionContents();
        this.getHandle().setPotionContents(new PotionContents(old.potion(), old.customColor(), old.customEffects().stream().filter(mobEffect -> !mobEffect.getEffect().equals(minecraft)).toList(), old.customName()));
        return true;
    }
    
    @Override
    public void setBasePotionData(final PotionData data) {
        this.setBasePotionType(CraftPotionUtil.fromBukkit(data));
    }
    
    @Override
    public PotionData getBasePotionData() {
        return CraftPotionUtil.toBukkit(this.getBasePotionType());
    }
    
    @Override
    public void setBasePotionType(final PotionType potionType) {
        if (potionType != null) {
            this.getHandle().setPotionContents(this.getHandle().getPotionContents().withPotion(CraftPotionType.bukkitToMinecraftHolder(potionType)));
        }
        else {
            final PotionContents old = this.getHandle().getPotionContents();
            this.getHandle().setPotionContents(new PotionContents(Optional.empty(), old.customColor(), old.customEffects(), old.customName()));
        }
    }
    
    @Override
    public PotionType getBasePotionType() {
        return this.getHandle().getPotionContents().potion().map((Function<? super net.minecraft.core.Holder<Potion>, ? extends PotionType>)CraftPotionType::minecraftHolderToBukkit).orElse(null);
    }
    
    @Override
    public void setColor(final Color color) {
        final int colorRGB = (color == null) ? -1 : color.asARGB();
        final PotionContents old = this.getHandle().getPotionContents();
        this.getHandle().setPotionContents(new PotionContents(old.potion(), Optional.of(colorRGB), old.customEffects(), old.customName()));
    }
    
    @Override
    public Color getColor() {
        final int color = this.getHandle().getColor();
        if (color == -1) {
            return null;
        }
        return Color.fromARGB(color);
    }
}
