package net.minecraft.world.item;

import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

public abstract class ThrowablePotionItem extends PotionItem implements ProjectileItem {
   public static float PROJECTILE_SHOOT_POWER = 0.5F;

   public ThrowablePotionItem(Item.Properties properties) {
      super(properties);
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack itemInHand = player.getItemInHand(hand);
      if (level instanceof ServerLevel serverLevel) {
         Projectile.Delayed<AbstractThrownPotion> thrownPotion = Projectile.spawnProjectileFromRotationDelayed(
            this::createPotion, serverLevel, itemInHand, player, -20.0F, PROJECTILE_SHOOT_POWER, 1.0F
         );
         PlayerLaunchProjectileEvent event = new PlayerLaunchProjectileEvent(
            (org.bukkit.entity.Player)player.getBukkitEntity(),
            CraftItemStack.asCraftMirror(itemInHand),
            (org.bukkit.entity.Projectile)thrownPotion.projectile().getBukkitEntity()
         );
         if (!event.callEvent() || !thrownPotion.attemptSpawn()) {
            player.containerMenu.forceHeldSlot(hand);
            return InteractionResult.FAIL;
         }

         if (event.shouldConsume()) {
            itemInHand.consume(1, player);
         } else {
            player.containerMenu.forceHeldSlot(hand);
         }
      }

      player.awardStat(Stats.ITEM_USED.get(this));
      return InteractionResult.SUCCESS;
   }

   protected abstract AbstractThrownPotion createPotion(ServerLevel var1, LivingEntity var2, ItemStack var3);

   protected abstract AbstractThrownPotion createPotion(Level var1, Position var2, ItemStack var3);

   @Override
   public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
      return this.createPotion(level, pos, stack);
   }

   @Override
   public ProjectileItem.DispenseConfig createDispenseConfig() {
      return ProjectileItem.DispenseConfig.builder()
         .uncertainty(ProjectileItem.DispenseConfig.DEFAULT.uncertainty() * 0.5F)
         .power(ProjectileItem.DispenseConfig.DEFAULT.power() * 1.25F)
         .build();
   }
}
