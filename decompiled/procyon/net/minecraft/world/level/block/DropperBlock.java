// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import com.mojang.logging.LogUtils;
import org.bukkit.inventory.Inventory;
import net.minecraft.world.Container;
import org.bukkit.event.Event;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import net.minecraft.world.CompoundContainer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class DropperBlock extends DispenserBlock
{
    private static final Logger LOGGER;
    public static final MapCodec<DropperBlock> CODEC;
    private static final DispenseItemBehavior DISPENSE_BEHAVIOUR;
    
    @Override
    public MapCodec<DropperBlock> codec() {
        return DropperBlock.CODEC;
    }
    
    public DropperBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected DispenseItemBehavior getDispenseMethod(final Level level, final ItemStack item) {
        return DropperBlock.DISPENSE_BEHAVIOUR;
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new DropperBlockEntity(pos, state);
    }
    
    @Override
    public void dispenseFrom(final ServerLevel level, final BlockState state, final BlockPos pos) {
        final DispenserBlockEntity dispenserBlockEntity = level.getBlockEntity(pos, BlockEntityType.DROPPER).orElse(null);
        if (dispenserBlockEntity == null) {
            DropperBlock.LOGGER.warn("Ignoring dispensing attempt for Dropper without matching block entity at {}", pos);
        }
        else {
            final BlockSource blockSource = new BlockSource(level, pos, state, dispenserBlockEntity);
            final int randomSlot = dispenserBlockEntity.getRandomSlot(level.random);
            if (randomSlot < 0) {
                if (CraftEventFactory.handleBlockFailedDispenseEvent(level, pos)) {
                    level.levelEvent(1001, pos, 0);
                }
            }
            else {
                final ItemStack item = dispenserBlockEntity.getItem(randomSlot);
                if (!item.isEmpty()) {
                    final Direction direction = level.getBlockState(pos).getValue(DispenserBlock.FACING);
                    final Container containerAt = HopperBlockEntity.getContainerAt(level, pos.relative(direction));
                    ItemStack itemStack;
                    if (containerAt == null) {
                        if (!CraftEventFactory.handleBlockPreDispenseEvent(level, pos, item, randomSlot)) {
                            return;
                        }
                        itemStack = DropperBlock.DISPENSE_BEHAVIOUR.dispense(blockSource, item);
                    }
                    else {
                        final CraftItemStack oitemstack = CraftItemStack.asCraftMirror(item.copyWithCount(1));
                        Inventory destinationInventory;
                        if (containerAt instanceof final CompoundContainer compoundContainer) {
                            destinationInventory = new CraftInventoryDoubleChest(compoundContainer);
                        }
                        else {
                            destinationInventory = containerAt.getOwner().getInventory();
                        }
                        final InventoryMoveItemEvent event = new InventoryMoveItemEvent(dispenserBlockEntity.getOwner().getInventory(), oitemstack, destinationInventory, true);
                        level.getCraftServer().getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return;
                        }
                        itemStack = HopperBlockEntity.addItem(dispenserBlockEntity, containerAt, CraftItemStack.asNMSCopy(event.getItem()), direction.getOpposite());
                        if (event.getItem().equals(oitemstack) && itemStack.isEmpty()) {
                            itemStack = item.copy();
                            itemStack.shrink(1);
                        }
                        else {
                            itemStack = item.copy();
                        }
                    }
                    dispenserBlockEntity.setItem(randomSlot, itemStack);
                }
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = BlockBehaviour.simpleCodec(DropperBlock::new);
        DISPENSE_BEHAVIOUR = new DefaultDispenseItemBehavior();
    }
}
