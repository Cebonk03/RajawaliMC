// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.inventory.ItemStack;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EnderpearlItem extends Item
{
    public static float PROJECTILE_SHOOT_POWER;
    
    public EnderpearlItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final net.minecraft.world.item.ItemStack itemInHand = player.getItemInHand(hand);
        if (level instanceof final ServerLevel serverLevel) {
            final Projectile.Delayed<ThrownEnderpearl> thrownEnderpearl = Projectile.spawnProjectileFromRotationDelayed(ThrownEnderpearl::new, serverLevel, itemInHand, player, 0.0f, EnderpearlItem.PROJECTILE_SHOOT_POWER, 1.0f);
            final PlayerLaunchProjectileEvent event = new PlayerLaunchProjectileEvent((org.bukkit.entity.Player)player.getBukkitEntity(), CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Projectile)thrownEnderpearl.projectile().getBukkitEntity());
            if (!event.callEvent() || !thrownEnderpearl.attemptSpawn()) {
                if (player instanceof final ServerPlayer serverPlayer) {
                    serverPlayer.deregisterEnderPearl(thrownEnderpearl.projectile());
                    serverPlayer.connection.send(new ClientboundCooldownPacket(player.getCooldowns().getCooldownGroup(itemInHand), 0));
                }
                player.containerMenu.forceHeldSlot(hand);
                return InteractionResult.FAIL;
            }
            if (event.shouldConsume()) {
                itemInHand.consume(1, player);
            }
            else {
                player.containerMenu.forceHeldSlot(hand);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_PEARL_THROW, SoundSource.NEUTRAL, 0.5f, 0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
            player.awardStat(Stats.ITEM_USED.get(this));
            player.getCooldowns().addCooldown(itemInHand, player.getAbilities().instabuild ? serverLevel.purpurConfig.enderPearlCooldownCreative : serverLevel.purpurConfig.enderPearlCooldown);
        }
        return InteractionResult.SUCCESS;
    }
    
    static {
        EnderpearlItem.PROJECTILE_SHOOT_POWER = 1.5f;
    }
}
