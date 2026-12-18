// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import java.util.Iterator;
import java.util.Collections;
import java.util.ArrayList;
import org.bukkit.potion.PotionEffectType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import org.bukkit.craftbukkit.CraftServer;
import io.papermc.paper.entity.PaperShearable;
import org.bukkit.entity.MushroomCow;

public class CraftMushroomCow extends CraftAbstractCow implements MushroomCow, PaperShearable
{
    public CraftMushroomCow(final CraftServer server, final net.minecraft.world.entity.animal.cow.MushroomCow entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.cow.MushroomCow getHandle() {
        return (net.minecraft.world.entity.animal.cow.MushroomCow)super.entity;
    }
    
    @Override
    public boolean hasEffectsForNextStew() {
        final SuspiciousStewEffects stewEffects = this.getHandle().stewEffects;
        return stewEffects != null && !stewEffects.effects().isEmpty();
    }
    
    @Override
    public List<PotionEffect> getEffectsForNextStew() {
        final SuspiciousStewEffects stewEffects = this.getHandle().stewEffects;
        if (stewEffects != null) {
            return stewEffects.effects().stream().map(recordSuspiciousEffect -> CraftPotionUtil.toBukkit(recordSuspiciousEffect.createEffectInstance())).toList();
        }
        return (List<PotionEffect>)ImmutableList.of();
    }
    
    @Override
    public boolean addEffectToNextStew(final PotionEffect potionEffect, final boolean overwrite) {
        Preconditions.checkArgument(potionEffect != null, (Object)"PotionEffect cannot be null");
        return this.addEffectToNextStew(SuspiciousEffectEntry.create(potionEffect.getType(), potionEffect.getDuration()), overwrite);
    }
    
    @Override
    public boolean addEffectToNextStew(final SuspiciousEffectEntry suspiciousEffectEntry, final boolean overwrite) {
        Preconditions.checkArgument(suspiciousEffectEntry != null, (Object)"SuspiciousEffectEntry cannot be null");
        final net.minecraft.core.Holder<MobEffect> minecraftPotionEffect = CraftPotionEffectType.bukkitToMinecraftHolder(suspiciousEffectEntry.effect());
        if (!overwrite && this.hasEffectForNextStew(suspiciousEffectEntry.effect())) {
            return false;
        }
        SuspiciousStewEffects stewEffects = this.getHandle().stewEffects;
        if (stewEffects == null) {
            stewEffects = SuspiciousStewEffects.EMPTY;
        }
        final SuspiciousStewEffects.Entry recordSuspiciousEffect = new SuspiciousStewEffects.Entry(minecraftPotionEffect, suspiciousEffectEntry.duration());
        this.removeEffectFromNextStew(suspiciousEffectEntry.effect());
        this.getHandle().stewEffects = stewEffects.withEffectAdded(recordSuspiciousEffect);
        return true;
    }
    
    @Override
    public boolean removeEffectFromNextStew(final PotionEffectType potionEffectType) {
        Preconditions.checkArgument(potionEffectType != null, (Object)"potionEffectType cannot be null");
        if (!this.hasEffectForNextStew(potionEffectType)) {
            return false;
        }
        final SuspiciousStewEffects stewEffects = this.getHandle().stewEffects;
        if (stewEffects == null) {
            return false;
        }
        final net.minecraft.core.Holder<MobEffect> minecraftPotionEffectType = CraftPotionEffectType.bukkitToMinecraftHolder(potionEffectType);
        this.getHandle().stewEffects = new SuspiciousStewEffects(stewEffects.effects().stream().filter(effect -> !effect.effect().equals(minecraftPotionEffectType)).toList());
        return true;
    }
    
    @Override
    public boolean hasEffectForNextStew(final PotionEffectType potionEffectType) {
        Preconditions.checkArgument(potionEffectType != null, (Object)"potionEffectType cannot be null");
        final SuspiciousStewEffects stewEffects = this.getHandle().stewEffects;
        if (stewEffects == null) {
            return false;
        }
        final net.minecraft.core.Holder<MobEffect> minecraftPotionEffectType = CraftPotionEffectType.bukkitToMinecraftHolder(potionEffectType);
        return stewEffects.effects().stream().anyMatch(recordSuspiciousEffect -> recordSuspiciousEffect.effect().equals(minecraftPotionEffectType));
    }
    
    @Override
    public void clearEffectsForNextStew() {
        this.getHandle().stewEffects = null;
    }
    
    @Override
    public Variant getVariant() {
        return Variant.values()[this.getHandle().getVariant().ordinal()];
    }
    
    @Override
    public void setVariant(final Variant variant) {
        Preconditions.checkArgument(variant != null, (Object)"Variant cannot be null");
        this.getHandle().setVariant(net.minecraft.world.entity.animal.cow.MushroomCow.Variant.values()[variant.ordinal()]);
    }
    
    @Override
    public List<SuspiciousEffectEntry> getStewEffects() {
        if (this.getHandle().stewEffects == null) {
            return List.of();
        }
        final List<SuspiciousEffectEntry> effectEntries = new ArrayList<SuspiciousEffectEntry>(this.getHandle().stewEffects.effects().size());
        for (final SuspiciousStewEffects.Entry effect : this.getHandle().stewEffects.effects()) {
            effectEntries.add(SuspiciousEffectEntry.create(CraftPotionEffectType.minecraftHolderToBukkit(effect.effect()), effect.duration()));
        }
        return Collections.unmodifiableList((List<? extends SuspiciousEffectEntry>)effectEntries);
    }
    
    @Override
    public void setStewEffects(final List<SuspiciousEffectEntry> effects) {
        if (effects.isEmpty()) {
            this.getHandle().stewEffects = null;
            return;
        }
        final List<SuspiciousStewEffects.Entry> nmsPairs = new ArrayList<SuspiciousStewEffects.Entry>(effects.size());
        for (final SuspiciousEffectEntry effect : effects) {
            nmsPairs.add(new SuspiciousStewEffects.Entry(CraftPotionEffectType.bukkitToMinecraftHolder(effect.effect()), effect.duration()));
        }
        this.getHandle().stewEffects = new SuspiciousStewEffects(nmsPairs);
    }
}
