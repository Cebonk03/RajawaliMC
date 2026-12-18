// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import java.util.UUID;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.Color;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import org.bukkit.potion.PotionType;
import org.bukkit.potion.PotionData;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Particle;

public interface AreaEffectCloud extends Entity
{
    int getDuration();
    
    void setDuration(final int p0);
    
    int getWaitTime();
    
    void setWaitTime(final int p0);
    
    int getReapplicationDelay();
    
    void setReapplicationDelay(final int p0);
    
    int getDurationOnUse();
    
    void setDurationOnUse(final int p0);
    
    float getRadius();
    
    void setRadius(final float p0);
    
    float getRadiusOnUse();
    
    void setRadiusOnUse(final float p0);
    
    float getRadiusPerTick();
    
    void setRadiusPerTick(final float p0);
    
    @NotNull
    Particle getParticle();
    
    void setParticle(@NotNull final Particle p0);
    
     <T> void setParticle(@NotNull final Particle p0, @Nullable final T p1);
    
    @Deprecated(since = "1.20.6", forRemoval = true)
    void setBasePotionData(@Nullable final PotionData p0);
    
    @Deprecated(since = "1.20.6", forRemoval = true)
    @Nullable
    PotionData getBasePotionData();
    
    void setBasePotionType(@Nullable final PotionType p0);
    
    @Nullable
    PotionType getBasePotionType();
    
    boolean hasCustomEffects();
    
    @NotNull
    List<PotionEffect> getCustomEffects();
    
    boolean addCustomEffect(@NotNull final PotionEffect p0, final boolean p1);
    
    boolean removeCustomEffect(@NotNull final PotionEffectType p0);
    
    boolean hasCustomEffect(@NotNull final PotionEffectType p0);
    
    void clearCustomEffects();
    
    @NotNull
    Color getColor();
    
    void setColor(@Nullable final Color p0);
    
    @Nullable
    ProjectileSource getSource();
    
    void setSource(@Nullable final ProjectileSource p0);
    
    @Nullable
    UUID getOwnerUniqueId();
    
    void setOwnerUniqueId(@Nullable final UUID p0);
}
