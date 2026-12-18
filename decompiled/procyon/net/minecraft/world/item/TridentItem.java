// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.MoverType;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class TridentItem extends Item implements ProjectileItem
{
    public static final int THROW_THRESHOLD_TIME = 10;
    public static final float BASE_DAMAGE = 8.0f;
    public static final float PROJECTILE_SHOOT_POWER = 2.5f;
    
    public TridentItem(final Properties properties) {
        super(properties);
    }
    
    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 8.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.9000000953674316, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();
    }
    
    public static Tool createToolProperties() {
        return new Tool(List.of(), 1.0f, 2, false);
    }
    
    @Override
    public ItemUseAnimation getUseAnimation(final ItemStack stack) {
        return ItemUseAnimation.TRIDENT;
    }
    
    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return 72000;
    }
    
    @Override
    public boolean releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int timeLeft) {
        if (!(entity instanceof Player)) {
            return false;
        }
        final Player player = (Player)entity;
        final int i = this.getUseDuration(stack, entity) - timeLeft;
        if (i < 10) {
            return false;
        }
        final float tridentSpinAttackStrength = EnchantmentHelper.getTridentSpinAttackStrength(stack, player);
        if (tridentSpinAttackStrength > 0.0f && !player.isInWaterOrRain()) {
            return false;
        }
        if (stack.nextDamageWillBreak()) {
            return false;
        }
        final Holder<SoundEvent> holder = EnchantmentHelper.pickHighestLevel(stack, EnchantmentEffectComponents.TRIDENT_SOUND).orElse(SoundEvents.TRIDENT_THROW);
        player.awardStat(Stats.ITEM_USED.get(this));
        if (level instanceof final ServerLevel serverLevel) {
            if (tridentSpinAttackStrength == 0.0f) {
                final ItemStack itemStack = stack.copyWithCount(1);
                final Projectile.Delayed<ThrownTrident> tridentDelayed = Projectile.spawnProjectileFromRotationDelayed(ThrownTrident::new, serverLevel, itemStack, player, 0.0f, 2.5f, 1.0f);
                final PlayerLaunchProjectileEvent event = new PlayerLaunchProjectileEvent((org.bukkit.entity.Player)player.getBukkitEntity(), CraftItemStack.asCraftMirror(stack), (org.bukkit.entity.Projectile)tridentDelayed.projectile().getBukkitEntity());
                if (!event.callEvent() || !tridentDelayed.attemptSpawn()) {
                    return false;
                }
                final ThrownTrident thrownTrident = tridentDelayed.projectile();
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
                level.playSound(null, thrownTrident, holder.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
                return true;
            }
            else {
                stack.hurtWithoutBreaking(1, player);
            }
        }
        if (tridentSpinAttackStrength <= 0.0f) {
            return false;
        }
        final float yRot = player.getYRot();
        final float xRot = player.getXRot();
        float f = -Mth.sin(yRot * 0.017453292f) * Mth.cos(xRot * 0.017453292f);
        float f2 = -Mth.sin(xRot * 0.017453292f);
        float f3 = Mth.cos(yRot * 0.017453292f) * Mth.cos(xRot * 0.017453292f);
        final float squareRoot = Mth.sqrt(f * f + f2 * f2 + f3 * f3);
        f *= tridentSpinAttackStrength / squareRoot;
        f2 *= tridentSpinAttackStrength / squareRoot;
        f3 *= tridentSpinAttackStrength / squareRoot;
        if (!CraftEventFactory.callPlayerRiptideEvent(player, stack, f, f2, f3)) {
            return false;
        }
        player.push(f, f2, f3);
        player.startAutoSpinAttack(20, 8.0f, stack);
        if (player.onGround()) {
            final float f4 = 1.1999999f;
            player.move(MoverType.SELF, new Vec3(0.0, 1.1999999284744263, 0.0));
        }
        level.playSound(null, player, holder.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
        return true;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.nextDamageWillBreak()) {
            return InteractionResult.FAIL;
        }
        if (EnchantmentHelper.getTridentSpinAttackStrength(itemInHand, player) > 0.0f && !player.isInWaterOrRain()) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }
    
    @Override
    public Projectile asProjectile(final Level level, final Position pos, final ItemStack stack, final Direction direction) {
        final ThrownTrident thrownTrident = new ThrownTrident(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
        thrownTrident.pickup = AbstractArrow.Pickup.ALLOWED;
        return thrownTrident;
    }
}
