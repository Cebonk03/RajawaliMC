// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.throwableitemprojectile;

import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class Snowball extends ThrowableItemProjectile
{
    public Snowball(final EntityType<? extends Snowball> type, final Level level) {
        super(type, level);
    }
    
    public Snowball(final Level level, final LivingEntity owner, final ItemStack item) {
        super(EntityType.SNOWBALL, owner, level, item);
    }
    
    public Snowball(final Level level, final double x, final double y, final double z, final ItemStack item) {
        super(EntityType.SNOWBALL, x, y, z, level, item);
    }
    
    @Override
    public boolean shouldBeSaved() {
        return !UniverseConfig.disableSavingSnowballs;
    }
    
    @Override
    public Item getDefaultItem() {
        return Items.SNOWBALL;
    }
    
    private ParticleOptions getParticle() {
        final ItemStack item = this.getItem();
        return item.isEmpty() ? ParticleTypes.ITEM_SNOWBALL : new ItemParticleOption(ParticleTypes.ITEM, item);
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 3) {
            final ParticleOptions particle = this.getParticle();
            for (int i = 0; i < 8; ++i) {
                this.level().addParticle(particle, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            }
        }
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Entity entity = result.getEntity();
        final int i = (entity.level().purpurConfig.snowballDamage >= 0) ? entity.level().purpurConfig.snowballDamage : ((entity instanceof Blaze) ? 3 : 0);
        entity.hurt(this.damageSources().thrown(this, this.getOwner()), (float)i);
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte)3);
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
}
