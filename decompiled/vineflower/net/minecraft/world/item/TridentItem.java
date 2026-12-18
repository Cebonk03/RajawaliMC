package net.minecraft.world.item;

import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

public class TridentItem extends Item implements ProjectileItem {
   public static final int THROW_THRESHOLD_TIME = 10;
   public static final float BASE_DAMAGE = 8.0F;
   public static final float PROJECTILE_SHOOT_POWER = 2.5F;

   public TridentItem(Item.Properties properties) {
      super(properties);
   }

   public static ItemAttributeModifiers createAttributes() {
      return ItemAttributeModifiers.builder()
         .add(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 8.0, AttributeModifier.Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .add(
            Attributes.ATTACK_SPEED,
            new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.9F, AttributeModifier.Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .build();
   }

   public static Tool createToolProperties() {
      return new Tool(List.of(), 1.0F, 2, false);
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack stack) {
      return ItemUseAnimation.TRIDENT;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   @Override
   public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
      if (entity instanceof Player player) {
         int i = this.getUseDuration(stack, entity) - timeLeft;
         if (i < 10) {
            return false;
         }

         float tridentSpinAttackStrength = EnchantmentHelper.getTridentSpinAttackStrength(stack, player);
         if (tridentSpinAttackStrength > 0.0F && !player.isInWaterOrRain()) {
            return false;
         }

         if (stack.nextDamageWillBreak()) {
            return false;
         }

         Holder<SoundEvent> holder = EnchantmentHelper.pickHighestLevel(stack, EnchantmentEffectComponents.TRIDENT_SOUND).orElse(SoundEvents.TRIDENT_THROW);
         player.awardStat(Stats.ITEM_USED.get(this));
         if (level instanceof ServerLevel serverLevel) {
            if (tridentSpinAttackStrength == 0.0F) {
               ItemStack itemStack = stack.copyWithCount(1);
               Projectile.Delayed<ThrownTrident> tridentDelayed = Projectile.spawnProjectileFromRotationDelayed(
                  ThrownTrident::new, serverLevel, itemStack, player, 0.0F, 2.5F, 1.0F
               );
               PlayerLaunchProjectileEvent event = new PlayerLaunchProjectileEvent(
                  (org.bukkit.entity.Player)player.getBukkitEntity(),
                  CraftItemStack.asCraftMirror(stack),
                  (org.bukkit.entity.Projectile)tridentDelayed.projectile().getBukkitEntity()
               );
               if (event.callEvent() && tridentDelayed.attemptSpawn()) {
                  ThrownTrident thrownTrident = tridentDelayed.projectile();
                  if (event.shouldConsume()) {
                     itemStack.hurtWithoutBreaking(1, player);
                  }

                  thrownTrident.pickupItemStack = itemStack.copy();
                  if (event.shouldConsume()) {
                     stack.consume(1, player);
                  }

                  if (player.hasInfiniteMaterials()) {
                     thrownTrident.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                  }

                  level.playSound(null, thrownTrident, holder.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                  return true;
               }

               return false;
            }

            stack.hurtWithoutBreaking(1, player);
         }

         if (tridentSpinAttackStrength > 0.0F) {
            float yRot = player.getYRot();
            float xRot = player.getXRot();
            float f = -Mth.sin(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));
            float f1 = -Mth.sin(xRot * (float) (Math.PI / 180.0));
            float f2 = Mth.cos(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));
            float squareRoot = Mth.sqrt(f * f + f1 * f1 + f2 * f2);
            f *= tridentSpinAttackStrength / squareRoot;
            f1 *= tridentSpinAttackStrength / squareRoot;
            f2 *= tridentSpinAttackStrength / squareRoot;
            if (!CraftEventFactory.callPlayerRiptideEvent(player, stack, f, f1, f2)) {
               return false;
            }

            player.push(f, f1, f2);
            player.startAutoSpinAttack(20, 8.0F, stack);
            if (player.onGround()) {
               float f3 = 1.1999999F;
               player.move(MoverType.SELF, new Vec3(0.0, 1.1999999F, 0.0));
            }

            level.playSound(null, player, holder.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack itemInHand = player.getItemInHand(hand);
      if (itemInHand.nextDamageWillBreak()) {
         return InteractionResult.FAIL;
      }

      if (EnchantmentHelper.getTridentSpinAttackStrength(itemInHand, player) > 0.0F && !player.isInWaterOrRain()) {
         return InteractionResult.FAIL;
      }

      player.startUsingItem(hand);
      return InteractionResult.CONSUME;
   }

   @Override
   public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
      ThrownTrident thrownTrident = new ThrownTrident(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
      thrownTrident.pickup = AbstractArrow.Pickup.ALLOWED;
      return thrownTrident;
   }
}
