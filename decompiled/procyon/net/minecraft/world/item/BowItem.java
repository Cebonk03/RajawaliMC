// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import java.util.function.Predicate;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.Projectile;
import java.util.List;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class BowItem extends ProjectileWeaponItem
{
    public static final int MAX_DRAW_DURATION = 20;
    public static final int DEFAULT_RANGE = 15;
    
    public BowItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public boolean releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int timeLeft) {
        if (!(entity instanceof Player)) {
            return false;
        }
        final Player player = (Player)entity;
        final ItemStack projectile = player.getProjectile(stack);
        if (projectile.isEmpty()) {
            return false;
        }
        final int i = this.getUseDuration(stack, entity) - timeLeft;
        final float powerForTime = getPowerForTime(i);
        if (powerForTime < 0.1) {
            return false;
        }
        final List<ItemStack> list = ProjectileWeaponItem.draw(stack, projectile, player);
        boolean playSound = true;
        if (level instanceof final ServerLevel serverLevel) {
            if (!list.isEmpty()) {
                playSound = this.shoot(serverLevel, player, player.getUsedItemHand(), stack, list, powerForTime * 3.0f, 1.0f, powerForTime == 1.0f, null, powerForTime);
            }
        }
        if (!UniverseConfig.cancelArrowShootSoundWhenShootEventIsCancelled || playSound) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0f, 1.0f / (level.getRandom().nextFloat() * 0.4f + 1.2f) + powerForTime * 0.5f);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }
    
    @Override
    protected void shootProjectile(final LivingEntity shooter, final Projectile projectile, final int index, final float velocity, final float inaccuracy, final float angle, final LivingEntity target) {
        projectile.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot() + angle, 0.0f, velocity, inaccuracy);
    }
    
    public static float getPowerForTime(final int charge) {
        float f = charge / 20.0f;
        f = (f * f + f * 2.0f) / 3.0f;
        if (f > 1.0f) {
            f = 1.0f;
        }
        return f;
    }
    
    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return 72000;
    }
    
    @Override
    public ItemUseAnimation getUseAnimation(final ItemStack stack) {
        return ItemUseAnimation.BOW;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final boolean flag = !player.getProjectile(itemInHand).isEmpty();
        if (!player.hasInfiniteMaterials() && !flag) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }
    
    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return ProjectileWeaponItem.ARROW_ONLY;
    }
    
    @Override
    public int getDefaultProjectileRange() {
        return 15;
    }
}
