// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;
import java.util.Map;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.LivingEntity;
import java.util.Set;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.entity.PotionSplashEvent;

@NullMarked
public class WaterBottleSplashEvent extends PotionSplashEvent
{
    private final Set<LivingEntity> rehydrate;
    private final Set<LivingEntity> extinguish;
    
    @ApiStatus.Internal
    public WaterBottleSplashEvent(final ThrownPotion potion, final Entity hitEntity, final Block hitBlock, final BlockFace hitFace, final Map<LivingEntity, Double> affectedEntities, final Set<LivingEntity> rehydrate, final Set<LivingEntity> extinguish) {
        super(potion, hitEntity, hitBlock, hitFace, affectedEntities);
        this.rehydrate = rehydrate;
        this.extinguish = extinguish;
    }
    
    public Collection<LivingEntity> getToDamage() {
        return this.affectedEntities.entrySet().stream().filter(entry -> entry.getValue() > 0.0).map((Function<? super Object, ?>)Map.Entry::getKey).collect((Collector<? super Object, ?, Collection<LivingEntity>>)Collectors.toUnmodifiableSet());
    }
    
    public void doNotDamageAsWaterSensitive(final LivingEntity entity) {
        this.affectedEntities.remove(entity);
    }
    
    public void damageAsWaterSensitive(final LivingEntity entity) {
        this.affectedEntities.put(entity, 1.0);
    }
    
    public Collection<LivingEntity> getToRehydrate() {
        return this.rehydrate;
    }
    
    public Collection<LivingEntity> getToExtinguish() {
        return this.extinguish;
    }
    
    @Deprecated(since = "1.19.3")
    @Override
    public Collection<LivingEntity> getAffectedEntities() {
        return super.getAffectedEntities();
    }
    
    @Deprecated(since = "1.19.3")
    @Override
    public double getIntensity(final LivingEntity entity) {
        return super.getIntensity(entity);
    }
    
    @Deprecated(since = "1.19.3")
    @Override
    public void setIntensity(final LivingEntity entity, final double intensity) {
        super.setIntensity(entity, intensity);
    }
}
