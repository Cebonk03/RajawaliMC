package net.minecraft.world.item;

import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

public class EnderpearlItem extends Item {
   public static float PROJECTILE_SHOOT_POWER = 1.5F;

   public EnderpearlItem(Item.Properties properties) {
      super(properties);
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack itemInHand = player.getItemInHand(hand);
      if (level instanceof ServerLevel serverLevel) {
         Projectile.Delayed<ThrownEnderpearl> thrownEnderpearl = Projectile.spawnProjectileFromRotationDelayed(
            ThrownEnderpearl::new, serverLevel, itemInHand, player, 0.0F, PROJECTILE_SHOOT_POWER, 1.0F
         );
         PlayerLaunchProjectileEvent event = new PlayerLaunchProjectileEvent(
            (org.bukkit.entity.Player)player.getBukkitEntity(),
            CraftItemStack.asCraftMirror(itemInHand),
            (org.bukkit.entity.Projectile)thrownEnderpearl.projectile().getBukkitEntity()
         );
         if (!event.callEvent() || !thrownEnderpearl.attemptSpawn()) {
            if (player instanceof ServerPlayer serverPlayer) {
               serverPlayer.deregisterEnderPearl(thrownEnderpearl.projectile());
               serverPlayer.connection.send(new ClientboundCooldownPacket(player.getCooldowns().getCooldownGroup(itemInHand), 0));
            }

            player.containerMenu.forceHeldSlot(hand);
            return InteractionResult.FAIL;
         }

         if (event.shouldConsume()) {
            itemInHand.consume(1, player);
         } else {
            player.containerMenu.forceHeldSlot(hand);
         }

         level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.ENDER_PEARL_THROW,
            SoundSource.NEUTRAL,
            0.5F,
            0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
         );
         player.awardStat(Stats.ITEM_USED.get(this));
         player.getCooldowns()
            .addCooldown(
               itemInHand, player.getAbilities().instabuild ? serverLevel.purpurConfig.enderPearlCooldownCreative : serverLevel.purpurConfig.enderPearlCooldown
            );
      }

      return InteractionResult.SUCCESS;
   }
}
