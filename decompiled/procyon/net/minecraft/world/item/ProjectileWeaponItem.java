// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Unit;
import net.minecraft.core.component.DataComponents;
import java.util.ArrayList;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.bukkit.event.entity.EntityShootBowEvent;
import net.minecraft.world.entity.projectile.Projectile;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Predicate;

public abstract class ProjectileWeaponItem extends Item
{
    public static final Predicate<ItemStack> ARROW_ONLY;
    public static final Predicate<ItemStack> ARROW_OR_FIREWORK;
    
    public ProjectileWeaponItem(final Properties properties) {
        super(properties);
    }
    
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return this.getAllSupportedProjectiles();
    }
    
    public abstract Predicate<ItemStack> getAllSupportedProjectiles();
    
    public static ItemStack getHeldProjectile(final LivingEntity shooter, final Predicate<ItemStack> isAmmo) {
        if (isAmmo.test(shooter.getItemInHand(InteractionHand.OFF_HAND))) {
            return shooter.getItemInHand(InteractionHand.OFF_HAND);
        }
        return isAmmo.test(shooter.getItemInHand(InteractionHand.MAIN_HAND)) ? shooter.getItemInHand(InteractionHand.MAIN_HAND) : ItemStack.EMPTY;
    }
    
    public abstract int getDefaultProjectileRange();
    
    protected boolean shoot(final ServerLevel level, final LivingEntity shooter, final InteractionHand hand, final ItemStack weapon, final List<ItemStack> projectileItems, final float velocity, final float inaccuracy, final boolean isCrit, final LivingEntity target, final float drawStrength) {
        final float f = EnchantmentHelper.processProjectileSpread(level, weapon, shooter, 0.0f);
        final float f2 = (projectileItems.size() == 1) ? 0.0f : (2.0f * f / (projectileItems.size() - 1));
        final float f3 = (projectileItems.size() - 1) % 2 * f2 / 2.0f;
        float f4 = 1.0f;
        for (int i = 0; i < projectileItems.size(); ++i) {
            final ItemStack itemStack = projectileItems.get(i);
            if (!itemStack.isEmpty()) {
                final float f5 = f3 + f4 * ((i + 1) / 2) * f2;
                f4 = -f4;
                final int i2 = i;
                final Projectile projectile = this.createProjectile(level, shooter, weapon, itemStack, isCrit);
                this.shootProjectile(shooter, projectile, i2, velocity, inaccuracy, f5, target);
                final EntityShootBowEvent event = CraftEventFactory.callEntityShootBowEvent(shooter, weapon, itemStack, projectile, hand, drawStrength, true);
                if (event.isCancelled()) {
                    event.getProjectile().remove();
                    return false;
                }
                if (event.getProjectile() == projectile.getBukkitEntity() && Projectile.spawnProjectile(projectile, level, itemStack).isRemoved()) {
                    return false;
                }
                weapon.hurtAndBreak(this.getDurabilityUse(itemStack), shooter, hand.asEquipmentSlot());
                if (weapon.isEmpty()) {
                    break;
                }
            }
        }
        return true;
    }
    
    protected int getDurabilityUse(final ItemStack stack) {
        return 1;
    }
    
    protected abstract void shootProjectile(final LivingEntity p0, final Projectile p1, final int p2, final float p3, final float p4, final float p5, final LivingEntity p6);
    
    protected Projectile createProjectile(final Level level, final LivingEntity shooter, final ItemStack weapon, final ItemStack ammo, final boolean isCrit) {
        final Item item = ammo.getItem();
        ArrowItem arrowItem3;
        if (item instanceof final ArrowItem arrowItem4) {
            final ArrowItem arrowItem = arrowItem3 = arrowItem4;
        }
        else {
            arrowItem3 = (ArrowItem)Items.ARROW;
        }
        final ArrowItem arrowItem2 = arrowItem3;
        final AbstractArrow abstractArrow = arrowItem2.createArrow(level, ammo, shooter, weapon);
        if (isCrit) {
            abstractArrow.setCritArrow(true);
        }
        return abstractArrow;
    }
    
    protected static List<ItemStack> draw(final ItemStack weapon, final ItemStack ammo, final LivingEntity shooter) {
        return draw(weapon, ammo, shooter, true);
    }
    
    protected static List<ItemStack> draw(final ItemStack weapon, final ItemStack ammo, final LivingEntity shooter, final boolean consume) {
        if (ammo.isEmpty()) {
            return List.of();
        }
        final Level level = shooter.level();
        int processProjectileCount;
        if (level instanceof final ServerLevel serverLevel) {
            processProjectileCount = EnchantmentHelper.processProjectileCount(serverLevel, weapon, shooter, 1);
        }
        else {
            processProjectileCount = 1;
        }
        final int i = processProjectileCount;
        final List<ItemStack> list = new ArrayList<ItemStack>(i);
        final ItemStack itemStack = ammo.copy();
        for (int i2 = 0; i2 < i; ++i2) {
            final ItemStack itemStack2 = useAmmo(weapon, (i2 == 0) ? ammo : itemStack, shooter, i2 > 0 || !consume);
            if (!itemStack2.isEmpty()) {
                list.add(itemStack2);
            }
        }
        return list;
    }
    
    protected static ItemStack useAmmo(final ItemStack weapon, final ItemStack ammo, final LivingEntity shooter, final boolean intangible) {
        int processAmmoUse = 0;
        Label_0044: {
            if (!intangible && !shooter.hasInfiniteMaterials()) {
                final Level level = shooter.level();
                if (level instanceof final ServerLevel serverLevel) {
                    processAmmoUse = EnchantmentHelper.processAmmoUse(serverLevel, weapon, ammo, 1);
                    break Label_0044;
                }
            }
            processAmmoUse = 0;
        }
        final int i = processAmmoUse;
        if (i > ammo.getCount()) {
            return ItemStack.EMPTY;
        }
        if (i == 0) {
            final ItemStack itemStack = ammo.copyWithCount(1);
            itemStack.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
            return itemStack;
        }
        final ItemStack itemStack = ammo.split(i);
        if (ammo.isEmpty() && shooter instanceof Player) {
            final Player player = (Player)shooter;
            player.getInventory().removeItem(ammo);
        }
        return itemStack;
    }
    
    static {
        ARROW_ONLY = (stack -> stack.is(ItemTags.ARROWS));
        ARROW_OR_FIREWORK = ProjectileWeaponItem.ARROW_ONLY.or(stack -> stack.is(Items.FIREWORK_ROCKET));
    }
}
