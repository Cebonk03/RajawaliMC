// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.throwableitemprojectile;

import org.bukkit.event.entity.LingeringPotionSplashEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class ThrownLingeringPotion extends AbstractThrownPotion
{
    public ThrownLingeringPotion(final EntityType<? extends ThrownLingeringPotion> type, final Level level) {
        super(type, level);
    }
    
    public ThrownLingeringPotion(final Level level, final LivingEntity owner, final ItemStack item) {
        super(EntityType.LINGERING_POTION, level, owner, item);
    }
    
    public ThrownLingeringPotion(final Level level, final double x, final double y, final double z, final ItemStack item) {
        super(EntityType.LINGERING_POTION, level, x, y, z, item);
    }
    
    @Override
    public Item getDefaultItem() {
        return Items.LINGERING_POTION;
    }
    
    public boolean onHitAsPotion(final ServerLevel level, final ItemStack stack, final HitResult hitResult) {
        final AreaEffectCloud areaEffectCloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
        final Entity owner = this.getOwner();
        if (owner instanceof final LivingEntity livingEntity) {
            areaEffectCloud.setOwner(livingEntity);
        }
        areaEffectCloud.setRadius(3.0f);
        areaEffectCloud.setRadiusOnUse(-0.5f);
        areaEffectCloud.setDuration(600);
        areaEffectCloud.setWaitTime(10);
        areaEffectCloud.setRadiusPerTick(-areaEffectCloud.getRadius() / areaEffectCloud.getDuration());
        areaEffectCloud.applyComponentsFromItemStack(stack);
        final boolean noEffects = this.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects();
        final LingeringPotionSplashEvent event = CraftEventFactory.callLingeringPotionSplashEvent(this, hitResult, areaEffectCloud);
        if (!event.isCancelled() && !areaEffectCloud.isRemoved() && (event.allowsEmptyCreation() || !noEffects || areaEffectCloud.potionContents.hasEffects())) {
            level.addFreshEntity(areaEffectCloud);
        }
        else {
            areaEffectCloud.discard(null);
        }
        return !event.isCancelled();
    }
}
