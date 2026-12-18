// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import com.destroystokyo.paper.event.player.PlayerElytraBoostEvent;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.bukkit.inventory.ItemStack;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import org.bukkit.entity.Firework;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class FireworkRocketItem extends Item implements ProjectileItem
{
    public static final byte[] CRAFTABLE_DURATIONS;
    public static final double ROCKET_PLACEMENT_OFFSET = 0.15;
    
    public FireworkRocketItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        final net.minecraft.world.entity.player.Player player = context.getPlayer();
        if (player != null && player.isFallFlying()) {
            return InteractionResult.PASS;
        }
        if (level instanceof final ServerLevel serverLevel) {
            final net.minecraft.world.item.ItemStack itemInHand = context.getItemInHand();
            final Vec3 clickLocation = context.getClickLocation();
            final Direction clickedFace = context.getClickedFace();
            final Projectile.Delayed<FireworkRocketEntity> fireworkRocketEntity = Projectile.spawnProjectileDelayed(new FireworkRocketEntity(level, context.getPlayer(), clickLocation.x + clickedFace.getStepX() * 0.15, clickLocation.y + clickedFace.getStepY() * 0.15, clickLocation.z + clickedFace.getStepZ() * 0.15, itemInHand), serverLevel, itemInHand, f -> f.spawningEntity = ((context.getPlayer() == null) ? null : context.getPlayer().getUUID()));
            final PlayerLaunchProjectileEvent event = new PlayerLaunchProjectileEvent((Player)context.getPlayer().getBukkitEntity(), CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Projectile)fireworkRocketEntity.projectile().getBukkitEntity());
            if (!event.callEvent() || !fireworkRocketEntity.attemptSpawn()) {
                return InteractionResult.PASS;
            }
            if (event.shouldConsume() && !context.getPlayer().hasInfiniteMaterials()) {
                itemInHand.shrink(1);
            }
            else {
                context.getPlayer().containerMenu.forceHeldSlot(context.getHand());
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public InteractionResult use(final Level level, final net.minecraft.world.entity.player.Player player, final InteractionHand hand) {
        if (player.isFallFlying()) {
            final net.minecraft.world.item.ItemStack itemInHand = player.getItemInHand(hand);
            if (level instanceof final ServerLevel serverLevel) {
                final Projectile.Delayed<FireworkRocketEntity> delayed = Projectile.spawnProjectileDelayed(new FireworkRocketEntity(level, itemInHand, player), serverLevel, itemInHand, f -> f.spawningEntity = player.getUUID());
                final PlayerElytraBoostEvent event = new PlayerElytraBoostEvent((Player)player.getBukkitEntity(), CraftItemStack.asCraftMirror(itemInHand), (Firework)delayed.projectile().getBukkitEntity(), CraftEquipmentSlot.getHand(hand));
                if (event.callEvent() && delayed.attemptSpawn()) {
                    player.awardStat(Stats.ITEM_USED.get(this));
                    if (player.dropAllLeashConnections(null)) {
                        level.playSound(null, player, SoundEvents.LEAD_BREAK, SoundSource.NEUTRAL, 1.0f, 1.0f);
                    }
                    if (event.shouldConsume() && !player.hasInfiniteMaterials()) {
                        itemInHand.shrink(1);
                    }
                    else {
                        player.containerMenu.forceHeldSlot(hand);
                    }
                }
                else {
                    player.containerMenu.forceHeldSlot(hand);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    @Override
    public Projectile asProjectile(final Level level, final Position pos, final net.minecraft.world.item.ItemStack stack, final Direction direction) {
        return new FireworkRocketEntity(level, stack.copyWithCount(1), pos.x(), pos.y(), pos.z(), true);
    }
    
    @Override
    public DispenseConfig createDispenseConfig() {
        return DispenseConfig.builder().positionFunction(FireworkRocketItem::getEntityJustOutsideOfBlockPos).uncertainty(1.0f).power(0.5f).overrideDispenseEvent(1004).build();
    }
    
    private static Vec3 getEntityJustOutsideOfBlockPos(final BlockSource blockSource, final Direction direction) {
        return blockSource.center().add(direction.getStepX() * 0.5000099999997474, direction.getStepY() * 0.5000099999997474, direction.getStepZ() * 0.5000099999997474);
    }
    
    static {
        CRAFTABLE_DURATIONS = new byte[] { 1, 2, 3 };
    }
}
