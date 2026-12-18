// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.projectiles;

import net.minecraft.core.Position;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import org.bukkit.entity.Firework;
import org.bukkit.entity.SmallFireball;
import org.bukkit.entity.WindCharge;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.TippedArrow;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LingeringPotion;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.ThrownExpBottle;
import org.bukkit.entity.Egg;
import net.minecraft.world.item.Items;
import org.bukkit.entity.Snowball;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import org.bukkit.entity.Projectile;
import java.util.function.Consumer;
import org.bukkit.util.Vector;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.Block;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.bukkit.projectiles.BlockProjectileSource;

public class CraftBlockProjectileSource implements BlockProjectileSource
{
    private final DispenserBlockEntity dispenserBlock;
    
    public CraftBlockProjectileSource(final DispenserBlockEntity dispenserBlock) {
        this.dispenserBlock = dispenserBlock;
    }
    
    @Override
    public Block getBlock() {
        return CraftBlock.at(this.dispenserBlock.getLevel(), this.dispenserBlock.getBlockPos());
    }
    
    @Override
    public <T extends Projectile> T launchProjectile(final Class<? extends T> projectile, final Vector velocity, final Consumer<? super T> function) {
        Preconditions.checkArgument(this.getBlock().getType() == Material.DISPENSER, (Object)"Block is no longer dispenser");
        final BlockSource blockSource = new BlockSource((ServerLevel)this.dispenserBlock.getLevel(), this.dispenserBlock.getBlockPos(), this.dispenserBlock.getBlockState(), this.dispenserBlock);
        final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
        final Level world = this.dispenserBlock.getLevel();
        Item item = null;
        if (Snowball.class.isAssignableFrom(projectile)) {
            item = Items.SNOWBALL;
        }
        else if (Egg.class.isAssignableFrom(projectile)) {
            item = Items.EGG;
        }
        else if (ThrownExpBottle.class.isAssignableFrom(projectile)) {
            item = Items.EXPERIENCE_BOTTLE;
        }
        else if (ThrownPotion.class.isAssignableFrom(projectile)) {
            if (LingeringPotion.class.isAssignableFrom(projectile)) {
                item = Items.LINGERING_POTION;
            }
            else {
                item = Items.SPLASH_POTION;
            }
        }
        else if (AbstractArrow.class.isAssignableFrom(projectile)) {
            if (TippedArrow.class.isAssignableFrom(projectile)) {
                item = Items.TIPPED_ARROW;
            }
            else if (SpectralArrow.class.isAssignableFrom(projectile)) {
                item = Items.SPECTRAL_ARROW;
            }
            else if (Arrow.class.isAssignableFrom(projectile)) {
                item = Items.ARROW;
            }
        }
        else if (Fireball.class.isAssignableFrom(projectile)) {
            if (WindCharge.class.isAssignableFrom(projectile)) {
                item = Items.WIND_CHARGE;
            }
            else if (SmallFireball.class.isAssignableFrom(projectile)) {
                item = Items.FIRE_CHARGE;
            }
        }
        else if (Firework.class.isAssignableFrom(projectile)) {
            item = Items.FIREWORK_ROCKET;
        }
        Preconditions.checkArgument(item instanceof ProjectileItem, "Projectile '%s' not supported", projectile.getSimpleName());
        final ItemStack itemstack = new ItemStack(item);
        final ProjectileItem projectileItem = (ProjectileItem)item;
        final ProjectileItem.DispenseConfig dispenseConfig = projectileItem.createDispenseConfig();
        final Position position = dispenseConfig.positionFunction().getDispensePosition(blockSource, direction);
        final net.minecraft.world.entity.projectile.Projectile launch = projectileItem.asProjectile(world, position, itemstack, direction);
        launch.projectileSource = this;
        projectileItem.shoot(launch, direction.getStepX(), direction.getStepY(), direction.getStepZ(), dispenseConfig.power(), dispenseConfig.uncertainty());
        if (velocity != null) {
            launch.getBukkitEntity().setVelocity(velocity);
        }
        if (function != null) {
            function.accept((Object)launch.getBukkitEntity());
        }
        world.addFreshEntity(launch);
        return (T)launch.getBukkitEntity();
    }
}
