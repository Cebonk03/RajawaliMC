// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.Optionull;
import net.minecraft.world.entity.EntityReference;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.projectiles.ProjectileSource;
import net.minecraft.world.item.alchemy.Potion;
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
import java.util.List;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.potion.PotionEffect;
import net.minecraft.world.item.alchemy.PotionContents;
import java.util.function.Function;
import java.util.Optional;
import org.bukkit.Color;
import org.bukkit.craftbukkit.CraftParticle;
import org.bukkit.Particle;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.AreaEffectCloud;

public class CraftAreaEffectCloud extends CraftEntity implements AreaEffectCloud
{
    public CraftAreaEffectCloud(final CraftServer server, final net.minecraft.world.entity.AreaEffectCloud entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.AreaEffectCloud getHandle() {
        return (net.minecraft.world.entity.AreaEffectCloud)super.entity;
    }
    
    @Override
    public int getDuration() {
        return this.getHandle().getDuration();
    }
    
    @Override
    public void setDuration(final int duration) {
        this.getHandle().setDuration(duration);
    }
    
    @Override
    public int getWaitTime() {
        return this.getHandle().waitTime;
    }
    
    @Override
    public void setWaitTime(final int waitTime) {
        this.getHandle().setWaitTime(waitTime);
    }
    
    @Override
    public int getReapplicationDelay() {
        return this.getHandle().reapplicationDelay;
    }
    
    @Override
    public void setReapplicationDelay(final int delay) {
        this.getHandle().reapplicationDelay = delay;
    }
    
    @Override
    public int getDurationOnUse() {
        return this.getHandle().durationOnUse;
    }
    
    @Override
    public void setDurationOnUse(final int duration) {
        this.getHandle().durationOnUse = duration;
    }
    
    @Override
    public float getRadius() {
        return this.getHandle().getRadius();
    }
    
    @Override
    public void setRadius(final float radius) {
        this.getHandle().setRadius(radius);
    }
    
    @Override
    public float getRadiusOnUse() {
        return this.getHandle().radiusOnUse;
    }
    
    @Override
    public void setRadiusOnUse(final float radius) {
        this.getHandle().setRadiusOnUse(radius);
    }
    
    @Override
    public float getRadiusPerTick() {
        return this.getHandle().radiusPerTick;
    }
    
    @Override
    public void setRadiusPerTick(final float radius) {
        this.getHandle().setRadiusPerTick(radius);
    }
    
    @Override
    public Particle getParticle() {
        return CraftParticle.minecraftToBukkit(this.getHandle().getParticle().getType());
    }
    
    @Override
    public void setParticle(final Particle particle) {
        this.setParticle(particle, (Object)null);
    }
    
    @Override
    public <T> void setParticle(final Particle particle, final T data) {
        this.getHandle().setCustomParticle(CraftParticle.createParticleParam(particle, data));
    }
    
    @Override
    public Color getColor() {
        return Color.fromRGB(this.getHandle().potionContents.getColor() & 0xFFFFFF);
    }
    
    @Override
    public void setColor(final Color color) {
        final PotionContents old = this.getHandle().potionContents;
        this.getHandle().setPotionContents(new PotionContents(old.potion(), Optional.ofNullable(color).map((Function<? super Color, ? extends Integer>)Color::asRGB), old.customEffects(), old.customName()));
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
        final PotionContents old = this.getHandle().potionContents;
        this.getHandle().setPotionContents(new PotionContents(old.potion(), old.customColor(), List.of(), old.customName()));
    }
    
    @Override
    public List<PotionEffect> getCustomEffects() {
        final ImmutableList.Builder<PotionEffect> builder = ImmutableList.builder();
        for (final MobEffectInstance effect : this.getHandle().potionContents.customEffects()) {
            builder.add(CraftPotionUtil.toBukkit(effect));
        }
        return builder.build();
    }
    
    @Override
    public boolean hasCustomEffect(final PotionEffectType type) {
        for (final MobEffectInstance effect : this.getHandle().potionContents.customEffects()) {
            if (CraftPotionUtil.equals(effect.getEffect(), type)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean hasCustomEffects() {
        return !this.getHandle().potionContents.customEffects().isEmpty();
    }
    
    @Override
    public boolean removeCustomEffect(final PotionEffectType effect) {
        if (!this.hasCustomEffect(effect)) {
            return false;
        }
        final net.minecraft.core.Holder<MobEffect> minecraft = CraftPotionEffectType.bukkitToMinecraftHolder(effect);
        final PotionContents old = this.getHandle().potionContents;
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
            this.getHandle().setPotionContents(this.getHandle().potionContents.withPotion(CraftPotionType.bukkitToMinecraftHolder(potionType)));
        }
        else {
            final PotionContents old = this.getHandle().potionContents;
            this.getHandle().setPotionContents(new PotionContents(Optional.empty(), old.customColor(), old.customEffects(), old.customName()));
        }
    }
    
    @Override
    public PotionType getBasePotionType() {
        return this.getHandle().potionContents.potion().map((Function<? super net.minecraft.core.Holder<Potion>, ? extends PotionType>)CraftPotionType::minecraftHolderToBukkit).orElse(null);
    }
    
    @Override
    public ProjectileSource getSource() {
        final net.minecraft.world.entity.LivingEntity source = this.getHandle().getOwner();
        return (source == null) ? null : ((LivingEntity)source.getBukkitEntity());
    }
    
    @Override
    public void setSource(final ProjectileSource shooter) {
        if (shooter instanceof final CraftLivingEntity craftLivingEntity) {
            this.getHandle().setOwner(craftLivingEntity.getHandle());
        }
        else {
            this.getHandle().setOwner(null);
        }
    }
    
    @Override
    public UUID getOwnerUniqueId() {
        return Optionull.map(this.getHandle().owner, EntityReference::getUUID);
    }
    
    @Override
    public void setOwnerUniqueId(final UUID ownerUuid) {
        this.getHandle().owner = ((ownerUuid == null) ? null : EntityReference.of(ownerUuid));
    }
}
