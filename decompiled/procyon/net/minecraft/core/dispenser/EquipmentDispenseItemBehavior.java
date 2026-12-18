// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

import org.bukkit.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockDispenseArmorEvent;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.Direction;
import javax.annotation.Nullable;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.item.ItemStack;

public class EquipmentDispenseItemBehavior extends DefaultDispenseItemBehavior
{
    public static final EquipmentDispenseItemBehavior INSTANCE;
    
    @Override
    protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
        return dispenseEquipment(blockSource, item, this) ? item : super.execute(blockSource, item);
    }
    
    @Deprecated
    @DoNotUse
    public static boolean dispenseEquipment(final BlockSource blockSource, final ItemStack item) {
        return dispenseEquipment(blockSource, item, null);
    }
    
    public static boolean dispenseEquipment(final BlockSource blockSource, final ItemStack item, @Nullable final DispenseItemBehavior currentBehavior) {
        final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
        final List<LivingEntity> entitiesOfClass = blockSource.level().getEntitiesOfClass(LivingEntity.class, new AABB(blockPos), entity -> entity.canEquipWithDispenser(item));
        if (entitiesOfClass.isEmpty()) {
            return false;
        }
        final LivingEntity livingEntity = entitiesOfClass.getFirst();
        final EquipmentSlot equipmentSlotForItem = livingEntity.getEquipmentSlotForItem(item);
        final ItemStack itemStack = item.copyWithCount(1);
        final Level world = blockSource.level();
        final Block block = CraftBlock.at(world, blockSource.pos());
        final CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemStack);
        final BlockDispenseArmorEvent event = new BlockDispenseArmorEvent(block, craftItem.clone(), (org.bukkit.entity.LivingEntity)livingEntity.getBukkitEntity());
        world.getCraftServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        boolean shrink = true;
        if (!event.getItem().equals(craftItem)) {
            shrink = false;
            final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
            final DispenseItemBehavior dispenseItemBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
            if (dispenseItemBehavior != DispenseItemBehavior.NOOP && (currentBehavior == null || dispenseItemBehavior != currentBehavior)) {
                dispenseItemBehavior.dispense(blockSource, eventStack);
                return true;
            }
        }
        livingEntity.setItemSlot(equipmentSlotForItem, CraftItemStack.asNMSCopy(event.getItem()));
        if (livingEntity instanceof final Mob mob) {
            mob.setGuaranteedDrop(equipmentSlotForItem);
            mob.setPersistenceRequired();
        }
        if (shrink) {
            item.shrink(1);
        }
        return true;
    }
    
    static {
        INSTANCE = new EquipmentDispenseItemBehavior();
    }
}
