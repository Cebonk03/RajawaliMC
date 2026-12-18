// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

import org.bukkit.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.util.Vector;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.EntityType;

public class BoatDispenseItemBehavior extends DefaultDispenseItemBehavior
{
    private final DefaultDispenseItemBehavior defaultDispenseItemBehavior;
    private final EntityType<? extends AbstractBoat> type;
    
    public BoatDispenseItemBehavior(final EntityType<? extends AbstractBoat> type) {
        this.defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();
        this.type = type;
    }
    
    public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
        final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
        final ServerLevel serverLevel = blockSource.level();
        final Vec3 vec3 = blockSource.center();
        final double d = 0.5625 + this.type.getWidth() / 2.0;
        final double d2 = vec3.x() + direction.getStepX() * d;
        final double d3 = vec3.y() + direction.getStepY() * 1.125f;
        final double d4 = vec3.z() + direction.getStepZ() * d;
        final BlockPos blockPos = blockSource.pos().relative(direction);
        double d5;
        if (serverLevel.getFluidState(blockPos).is(FluidTags.WATER)) {
            d5 = 1.0;
        }
        else {
            if (!serverLevel.getBlockState(blockPos).isAir() || !serverLevel.getFluidState(blockPos.below()).is(FluidTags.WATER)) {
                return this.defaultDispenseItemBehavior.dispense(blockSource, item);
            }
            d5 = 0.0;
        }
        final ItemStack singleItemStack = item.copyWithCount(1);
        final Block block = CraftBlock.at(serverLevel, blockSource.pos());
        final CraftItemStack craftItem = CraftItemStack.asCraftMirror(singleItemStack);
        final BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new Vector(d2, d3 + d5, d4));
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
        final AbstractBoat abstractBoat = (AbstractBoat)this.type.create(serverLevel, EntitySpawnReason.DISPENSER);
        if (abstractBoat != null) {
            abstractBoat.setInitialPos(event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ());
            EntityType.createDefaultStackConfig(serverLevel, item, null).accept(abstractBoat);
            abstractBoat.setYRot(direction.toYRot());
            if (serverLevel.addFreshEntity(abstractBoat) && shrink) {
                item.shrink(1);
            }
        }
        return item;
    }
    
    @Override
    protected void playSound(final BlockSource blockSource) {
        blockSource.level().levelEvent(1000, blockSource.pos(), 0);
    }
}
