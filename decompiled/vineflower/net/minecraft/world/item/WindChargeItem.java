package net.minecraft.world.item;

import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

public class WindChargeItem extends Item implements ProjectileItem {
   public static float PROJECTILE_SHOOT_POWER = 1.5F;

   public WindChargeItem(Item.Properties properties) {
      super(properties);
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack itemInHand = player.getItemInHand(hand);
      if (level instanceof ServerLevel serverLevel) {
         Projectile.Delayed<WindCharge> windCharge = Projectile.spawnProjectileFromRotationDelayed(
            (level1, owner, spawnedFrom) -> new WindCharge(player, level, player.position().x(), player.getEyePosition().y(), player.position().z()),
            serverLevel,
            itemInHand,
            player,
            0.0F,
            PROJECTILE_SHOOT_POWER,
            1.0F
         );
         PlayerLaunchProjectileEvent event = new PlayerLaunchProjectileEvent(
            (org.bukkit.entity.Player)player.getBukkitEntity(),
            CraftItemStack.asCraftMirror(itemInHand),
            (org.bukkit.entity.Projectile)windCharge.projectile().getBukkitEntity()
         );
         if (!event.callEvent() || !windCharge.attemptSpawn()) {
            player.containerMenu.forceHeldSlot(hand);
            if (player instanceof ServerPlayer serverPlayer) {
               serverPlayer.connection.send(new ClientboundCooldownPacket(player.getCooldowns().getCooldownGroup(itemInHand), 0));
            }

            return InteractionResult.FAIL;
         }

         player.awardStat(Stats.ITEM_USED.get(this));
         if (event.shouldConsume()) {
            itemInHand.consume(1, player);
         } else if (!player.hasInfiniteMaterials()) {
            player.containerMenu.forceHeldSlot(hand);
         }
      }

      level.playSound(
         null,
         player.getX(),
         player.getY(),
         player.getZ(),
         SoundEvents.WIND_CHARGE_THROW,
         SoundSource.NEUTRAL,
         0.5F,
         0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
      );
      return InteractionResult.SUCCESS;
   }

   @Override
   public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
      RandomSource random = level.getRandom();
      double d = random.triangle(direction.getStepX(), 0.11485000000000001);
      double d1 = random.triangle(direction.getStepY(), 0.11485000000000001);
      double d2 = random.triangle(direction.getStepZ(), 0.11485000000000001);
      Vec3 vec3 = new Vec3(d, d1, d2);
      WindCharge windCharge = new WindCharge(level, pos.x(), pos.y(), pos.z(), vec3);
      windCharge.setDeltaMovement(vec3);
      return windCharge;
   }

   @Override
   public void shoot(Projectile projectile, double x, double y, double z, float velocity, float inaccuracy) {
   }

   @Override
   public ProjectileItem.DispenseConfig createDispenseConfig() {
      return ProjectileItem.DispenseConfig.builder()
         .positionFunction((source, direction) -> DispenserBlock.getDispensePosition(source, 1.0, Vec3.ZERO))
         .uncertainty(6.6666665F)
         .power(1.0F)
         .overrideDispenseEvent(1051)
         .build();
   }
}
