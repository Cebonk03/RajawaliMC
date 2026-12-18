// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LivingEntity;

public interface CrossbowAttackMob extends RangedAttackMob
{
    void setChargingCrossbow(final boolean p0);
    
    LivingEntity getTarget();
    
    void onCrossbowAttackPerformed();
    
    default void performCrossbowAttack(final LivingEntity user, final float velocity) {
        final InteractionHand weaponHoldingHand = ProjectileUtil.getWeaponHoldingHand(user, Items.CROSSBOW);
        final ItemStack itemInHand = user.getItemInHand(weaponHoldingHand);
        final Item item = itemInHand.getItem();
        if (item instanceof final CrossbowItem crossbowItem) {
            crossbowItem.performShooting(user.level(), user, weaponHoldingHand, itemInHand, velocity, (float)(14 - user.level().getDifficulty().getId() * 4), this.getTarget());
        }
        this.onCrossbowAttackPerformed();
    }
}
