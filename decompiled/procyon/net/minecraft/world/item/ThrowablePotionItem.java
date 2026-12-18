// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import org.bukkit.inventory.ItemStack;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public abstract class ThrowablePotionItem extends PotionItem implements ProjectileItem
{
    public static float PROJECTILE_SHOOT_POWER;
    
    public ThrowablePotionItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final net.minecraft.world.item.ItemStack itemInHand = player.getItemInHand(hand);
        if (level instanceof final ServerLevel serverLevel) {
            final Projectile.Delayed<AbstractThrownPotion> thrownPotion = Projectile.spawnProjectileFromRotationDelayed(this::createPotion, serverLevel, itemInHand, player, -20.0f, ThrowablePotionItem.PROJECTILE_SHOOT_POWER, 1.0f);
            final PlayerLaunchProjectileEvent event = new PlayerLaunchProjectileEvent((org.bukkit.entity.Player)player.getBukkitEntity(), CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Projectile)thrownPotion.projectile().getBukkitEntity());
            if (!event.callEvent() || !thrownPotion.attemptSpawn()) {
                player.containerMenu.forceHeldSlot(hand);
                return InteractionResult.FAIL;
            }
            if (event.shouldConsume()) {
                itemInHand.consume(1, player);
            }
            else {
                player.containerMenu.forceHeldSlot(hand);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
    
    protected abstract AbstractThrownPotion createPotion(final ServerLevel p0, final LivingEntity p1, final net.minecraft.world.item.ItemStack p2);
    
    protected abstract AbstractThrownPotion createPotion(final Level p0, final Position p1, final net.minecraft.world.item.ItemStack p2);
    
    @Override
    public Projectile asProjectile(final Level level, final Position pos, final net.minecraft.world.item.ItemStack stack, final Direction direction) {
        return this.createPotion(level, pos, stack);
    }
    
    @Override
    public DispenseConfig createDispenseConfig() {
        return DispenseConfig.builder().uncertainty(DispenseConfig.DEFAULT.uncertainty() * 0.5f).power(DispenseConfig.DEFAULT.power() * 1.25f).build();
    }
    
    static {
        ThrowablePotionItem.PROJECTILE_SHOOT_POWER = 0.5f;
    }
}
