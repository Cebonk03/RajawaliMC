// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.inventory.ItemStack;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ExperienceBottleItem extends Item implements ProjectileItem
{
    public ExperienceBottleItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final net.minecraft.world.item.ItemStack itemInHand = player.getItemInHand(hand);
        if (level instanceof final ServerLevel serverLevel) {
            final Projectile.Delayed<ThrownExperienceBottle> thrownExperienceBottle = Projectile.spawnProjectileFromRotationDelayed(ThrownExperienceBottle::new, serverLevel, itemInHand, player, -20.0f, 0.7f, 1.0f);
            final PlayerLaunchProjectileEvent event = new PlayerLaunchProjectileEvent((org.bukkit.entity.Player)player.getBukkitEntity(), CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Projectile)thrownExperienceBottle.projectile().getBukkitEntity());
            if (!event.callEvent() || !thrownExperienceBottle.attemptSpawn()) {
                player.containerMenu.forceHeldSlot(hand);
                return InteractionResult.FAIL;
            }
            if (event.shouldConsume()) {
                itemInHand.consume(1, player);
            }
            else {
                player.containerMenu.forceHeldSlot(hand);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_BOTTLE_THROW, SoundSource.NEUTRAL, 0.5f, 0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public Projectile asProjectile(final Level level, final Position pos, final net.minecraft.world.item.ItemStack stack, final Direction direction) {
        return new ThrownExperienceBottle(level, pos.x(), pos.y(), pos.z(), stack);
    }
    
    @Override
    public DispenseConfig createDispenseConfig() {
        return DispenseConfig.builder().uncertainty(DispenseConfig.DEFAULT.uncertainty() * 0.5f).power(DispenseConfig.DEFAULT.power() * 1.25f).build();
    }
}
