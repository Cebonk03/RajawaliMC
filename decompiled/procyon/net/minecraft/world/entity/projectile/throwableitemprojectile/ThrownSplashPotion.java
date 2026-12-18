// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.throwableitemprojectile;

import net.minecraft.core.Holder;
import org.bukkit.event.entity.PotionSplashEvent;
import java.util.Iterator;
import java.util.Map;
import java.util.List;
import net.minecraft.world.phys.AABB;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import java.util.HashMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class ThrownSplashPotion extends AbstractThrownPotion
{
    public ThrownSplashPotion(final EntityType<? extends ThrownSplashPotion> type, final Level level) {
        super(type, level);
    }
    
    public ThrownSplashPotion(final Level level, final LivingEntity owner, final ItemStack item) {
        super(EntityType.SPLASH_POTION, level, owner, item);
    }
    
    public ThrownSplashPotion(final Level level, final double x, final double y, final double z, final ItemStack stack) {
        super(EntityType.SPLASH_POTION, level, x, y, z, stack);
    }
    
    @Override
    public Item getDefaultItem() {
        return Items.SPLASH_POTION;
    }
    
    public boolean onHitAsPotion(final ServerLevel level, final ItemStack stack, final HitResult hitResult) {
        final PotionContents potionContents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        final float orDefault = stack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0f);
        final Iterable<MobEffectInstance> allEffects = potionContents.getAllEffects();
        final AABB aabb = this.getBoundingBox().move(hitResult.getLocation().subtract(this.position()));
        final AABB aabb2 = aabb.inflate(4.0, 2.0, 4.0);
        final List<LivingEntity> entitiesOfClass = this.level().getEntitiesOfClass(LivingEntity.class, aabb2);
        final Map<org.bukkit.entity.LivingEntity, Double> affected = new HashMap<org.bukkit.entity.LivingEntity, Double>();
        final float f = ProjectileUtil.computeMargin(this);
        if (!entitiesOfClass.isEmpty()) {
            final Entity effectSource = this.getEffectSource();
            for (final LivingEntity livingEntity : entitiesOfClass) {
                if (livingEntity.isAffectedByPotions()) {
                    final double d = aabb.distanceToSqr(livingEntity.getBoundingBox().inflate(f));
                    if (d >= 16.0) {
                        continue;
                    }
                    final double d2 = 1.0 - Math.sqrt(d) / 4.0;
                    affected.put(livingEntity.getBukkitLivingEntity(), d2);
                }
            }
        }
        final PotionSplashEvent event = CraftEventFactory.callPotionSplashEvent(this, hitResult, affected);
        if (!event.isCancelled() && !entitiesOfClass.isEmpty()) {
            final Entity effectSource2 = this.getEffectSource();
            for (final org.bukkit.entity.LivingEntity victim : event.getAffectedEntities()) {
                if (victim instanceof final CraftLivingEntity craftLivingEntity) {
                    final LivingEntity livingEntity2 = craftLivingEntity.getHandle();
                    final double d3 = event.getIntensity(victim);
                    for (final MobEffectInstance mobEffectInstance : allEffects) {
                        final Holder<MobEffect> effect = mobEffectInstance.getEffect();
                        if (effect.value().isInstantenous()) {
                            effect.value().applyInstantenousEffect(level, this, this.getOwner(), livingEntity2, mobEffectInstance.getAmplifier(), d3);
                        }
                        else {
                            final int i = mobEffectInstance.mapDuration(i1 -> (int)(d1 * i1 * orDefault + 0.5));
                            final MobEffectInstance mobEffectInstance2 = new MobEffectInstance(effect, i, mobEffectInstance.getAmplifier(), mobEffectInstance.isAmbient(), mobEffectInstance.isVisible());
                            if (mobEffectInstance2.endsWithin(20)) {
                                continue;
                            }
                            livingEntity2.addEffect(mobEffectInstance2, effectSource2, EntityPotionEffectEvent.Cause.POTION_SPLASH);
                        }
                    }
                }
            }
        }
        return !event.isCancelled();
    }
}
