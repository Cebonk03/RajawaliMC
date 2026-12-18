// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class SpectralArrowItem extends ArrowItem
{
    public SpectralArrowItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public AbstractArrow createArrow(final Level level, final ItemStack ammo, final LivingEntity shooter, final ItemStack weapon) {
        return new SpectralArrow(level, shooter, ammo.copyWithCount(1), weapon);
    }
    
    @Override
    public Projectile asProjectile(final Level level, final Position pos, final ItemStack stack, final Direction direction) {
        final SpectralArrow spectralArrow = new SpectralArrow(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null);
        spectralArrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return spectralArrow;
    }
}
