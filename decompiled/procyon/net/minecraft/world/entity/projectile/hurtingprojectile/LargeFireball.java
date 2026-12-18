// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.hurtingprojectile;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.EntityHitResult;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.entity.Explosive;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class LargeFireball extends Fireball
{
    private static final byte DEFAULT_EXPLOSION_POWER = 1;
    public int explosionPower;
    
    public LargeFireball(final EntityType<? extends LargeFireball> type, final Level level) {
        super(type, level);
        this.explosionPower = 1;
        boolean isIncendiary = false;
        Label_0048: {
            if (level instanceof final ServerLevel serverLevel) {
                if (serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                    isIncendiary = true;
                    break Label_0048;
                }
            }
            isIncendiary = false;
        }
        super.isIncendiary = isIncendiary;
    }
    
    public LargeFireball(final Level level, final LivingEntity owner, final Vec3 movement, final int explosionPower) {
        super(EntityType.FIREBALL, owner, movement, level);
        this.explosionPower = 1;
        this.explosionPower = explosionPower;
        boolean isIncendiary = false;
        Label_0060: {
            if (level instanceof final ServerLevel serverLevel) {
                if (serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                    isIncendiary = true;
                    break Label_0060;
                }
            }
            isIncendiary = false;
        }
        super.isIncendiary = isIncendiary;
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final ExplosionPrimeEvent event = new ExplosionPrimeEvent((Explosive)this.getBukkitEntity());
            if (event.callEvent()) {
                this.level().explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
            }
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final Entity var6 = result.getEntity();
            final Entity owner = this.getOwner();
            final DamageSource damageSource = this.damageSources().fireball(this, owner);
            var6.hurtServer(serverLevel, damageSource, 6.0f);
            EnchantmentHelper.doPostAttackEffects(serverLevel, var6, damageSource);
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte("ExplosionPower", (byte)this.explosionPower);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        final byte byteOr = input.getByteOr("ExplosionPower", (byte)1);
        this.explosionPower = byteOr;
        super.bukkitYield = byteOr;
    }
}
