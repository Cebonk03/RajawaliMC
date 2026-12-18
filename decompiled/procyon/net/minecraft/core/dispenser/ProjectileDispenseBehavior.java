// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

import org.bukkit.block.Block;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.util.Vector;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ProjectileItem;

public class ProjectileDispenseBehavior extends DefaultDispenseItemBehavior
{
    private final ProjectileItem projectileItem;
    private final ProjectileItem.DispenseConfig dispenseConfig;
    
    public ProjectileDispenseBehavior(final Item projectile) {
        if (projectile instanceof final ProjectileItem projectileItem) {
            this.projectileItem = projectileItem;
            this.dispenseConfig = projectileItem.createDispenseConfig();
            return;
        }
        throw new IllegalArgumentException(String.valueOf(projectile) + " not instance of " + ProjectileItem.class.getSimpleName());
    }
    
    public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
        final ServerLevel serverLevel = blockSource.level();
        final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
        final Position dispensePosition = this.dispenseConfig.positionFunction().getDispensePosition(blockSource, direction);
        final ItemStack singleItemStack = item.copyWithCount(1);
        final Block block = CraftBlock.at(serverLevel, blockSource.pos());
        final CraftItemStack craftItem = CraftItemStack.asCraftMirror(singleItemStack);
        final BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new Vector(direction.getStepX(), direction.getStepY(), direction.getStepZ()));
        serverLevel.getCraftServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return item;
        }
        boolean shrink = true;
        if (!event.getItem().equals(craftItem)) {
            shrink = false;
            final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
            final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                dispenseBehavior.dispense(blockSource, eventStack);
                return item;
            }
        }
        if (!singleItemStack.isEmpty()) {
            final Projectile projectile = Projectile.spawnProjectileUsingShoot(this.projectileItem.asProjectile(serverLevel, dispensePosition, CraftItemStack.unwrap(event.getItem()), direction), serverLevel, singleItemStack, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), this.dispenseConfig.power(), this.dispenseConfig.uncertainty());
            projectile.projectileSource = new CraftBlockProjectileSource(blockSource.blockEntity());
        }
        if (shrink) {
            item.shrink(1);
        }
        return item;
    }
    
    @Override
    protected void playSound(final BlockSource blockSource) {
        blockSource.level().levelEvent(this.dispenseConfig.overrideDispenseEvent().orElse(1002), blockSource.pos(), 0);
    }
}
