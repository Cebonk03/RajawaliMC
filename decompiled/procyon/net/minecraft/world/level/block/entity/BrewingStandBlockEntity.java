// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueInput;
import org.bukkit.inventory.InventoryHolder;
import net.minecraft.world.Containers;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.inventory.BrewerInventory;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BrewingStandBlock;
import java.util.Arrays;
import org.bukkit.event.block.BrewingStartEvent;
import org.bukkit.block.Block;
import org.bukkit.event.inventory.BrewingStandFuelEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.WorldlyContainer;

public class BrewingStandBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer
{
    private static final int INGREDIENT_SLOT = 3;
    private static final int FUEL_SLOT = 4;
    private static final int[] SLOTS_FOR_UP;
    private static final int[] SLOTS_FOR_DOWN;
    private static final int[] SLOTS_FOR_SIDES;
    public static final int FUEL_USES = 20;
    public static final int DATA_BREW_TIME = 0;
    public static final int DATA_FUEL_USES = 1;
    public static final int NUM_DATA_VALUES = 2;
    private static final short DEFAULT_BREW_TIME = 0;
    private static final byte DEFAULT_FUEL = 0;
    private static final Component DEFAULT_NAME;
    private NonNullList<ItemStack> items;
    public int brewTime;
    public int recipeBrewTime;
    private boolean[] lastPotionCount;
    private Item ingredient;
    public int fuel;
    protected final ContainerData dataAccess;
    public List<HumanEntity> transaction;
    private int maxStack;
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
        this.transaction.add(player);
    }
    
    @Override
    public void onClose(final CraftHumanEntity player) {
        this.transaction.remove(player);
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return this.transaction;
    }
    
    @Override
    public List<ItemStack> getContents() {
        return this.items;
    }
    
    @Override
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    public BrewingStandBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.BREWING_STAND, pos, blockState);
        this.items = new InternalBackedNonNullList(5);
        this.recipeBrewTime = 400;
        this.dataAccess = new ContainerData() {
            @Override
            public int get(final int index) {
                return switch (index) {
                    case 0 -> BrewingStandBlockEntity.this.brewTime;
                    case 1 -> BrewingStandBlockEntity.this.fuel;
                    case 2 -> BrewingStandBlockEntity.this.recipeBrewTime;
                    default -> 0;
                };
            }
            
            @Override
            public void set(final int index, final int value) {
                switch (index) {
                    case 0: {
                        BrewingStandBlockEntity.this.brewTime = value;
                        break;
                    }
                    case 1: {
                        BrewingStandBlockEntity.this.fuel = value;
                        break;
                    }
                    case 2: {
                        BrewingStandBlockEntity.this.recipeBrewTime = value;
                        break;
                    }
                }
            }
            
            @Override
            public int getCount() {
                return 3;
            }
        };
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
    }
    
    @Override
    protected Component getDefaultName() {
        return BrewingStandBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    public int getContainerSize() {
        return this.items.size();
    }
    
    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }
    
    @Override
    protected void setItems(final NonNullList<ItemStack> items) {
        this.items = items;
    }
    
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final BrewingStandBlockEntity blockEntity) {
        final ItemStack itemStack = blockEntity.items.get(4);
        if (blockEntity.fuel <= 0 && itemStack.is(ItemTags.BREWING_FUEL)) {
            final BrewingStandFuelEvent event = new BrewingStandFuelEvent(CraftBlock.at(level, pos), CraftItemStack.asCraftMirror(itemStack), 20);
            if (!event.callEvent()) {
                return;
            }
            blockEntity.fuel = event.getFuelPower();
            if (blockEntity.fuel > 0 && event.isConsuming()) {
                itemStack.shrink(1);
            }
            BlockEntity.setChanged(level, pos, state);
        }
        final boolean isBrewable = isBrewable(level.potionBrewing(), blockEntity.items);
        final boolean flag = blockEntity.brewTime > 0;
        final ItemStack itemStack2 = blockEntity.items.get(3);
        if (flag) {
            --blockEntity.brewTime;
            final boolean flag2 = blockEntity.brewTime == 0;
            if (flag2 && isBrewable) {
                doBrew(level, pos, blockEntity.items, blockEntity);
            }
            else if (!isBrewable || !itemStack2.is(blockEntity.ingredient)) {
                blockEntity.brewTime = 0;
            }
            BlockEntity.setChanged(level, pos, state);
        }
        else if (isBrewable && blockEntity.fuel > 0) {
            --blockEntity.fuel;
            final BrewingStartEvent event2 = new BrewingStartEvent(CraftBlock.at(level, pos), CraftItemStack.asCraftMirror(itemStack2), 400);
            event2.callEvent();
            blockEntity.recipeBrewTime = event2.getRecipeBrewTime();
            blockEntity.brewTime = event2.getBrewingTime();
            blockEntity.ingredient = itemStack2.getItem();
            BlockEntity.setChanged(level, pos, state);
        }
        final boolean[] potionBits = blockEntity.getPotionBits();
        if (!Arrays.equals(potionBits, blockEntity.lastPotionCount)) {
            blockEntity.lastPotionCount = potionBits;
            BlockState blockState = state;
            if (!(state.getBlock() instanceof BrewingStandBlock)) {
                return;
            }
            for (int i = 0; i < BrewingStandBlock.HAS_BOTTLE.length; ++i) {
                blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)BrewingStandBlock.HAS_BOTTLE[i], potionBits[i]);
            }
            level.setBlock(pos, blockState, 2);
        }
    }
    
    private boolean[] getPotionBits() {
        final boolean[] flags = new boolean[3];
        for (int i = 0; i < 3; ++i) {
            if (!this.items.get(i).isEmpty()) {
                flags[i] = true;
            }
        }
        return flags;
    }
    
    private static boolean isBrewable(final PotionBrewing potionBrewing, final NonNullList<ItemStack> items) {
        final ItemStack itemStack = items.get(3);
        if (itemStack.isEmpty()) {
            return false;
        }
        if (!potionBrewing.isIngredient(itemStack)) {
            return false;
        }
        for (int i = 0; i < 3; ++i) {
            final ItemStack itemStack2 = items.get(i);
            if (!itemStack2.isEmpty() && potionBrewing.hasMix(itemStack2, itemStack)) {
                return true;
            }
        }
        return false;
    }
    
    private static void doBrew(final Level level, final BlockPos pos, final NonNullList<ItemStack> items, final BrewingStandBlockEntity brewingStandBlockEntity) {
        ItemStack itemStack = items.get(3);
        final PotionBrewing potionBrewing = level.potionBrewing();
        final InventoryHolder owner = brewingStandBlockEntity.getOwner();
        final List<org.bukkit.inventory.ItemStack> brewResults = new ArrayList<org.bukkit.inventory.ItemStack>(3);
        for (int i = 0; i < 3; ++i) {
            brewResults.add(i, CraftItemStack.asCraftMirror(potionBrewing.mix(itemStack, items.get(i))));
        }
        if (owner != null) {
            final BrewEvent event = new BrewEvent(CraftBlock.at(level, pos), (BrewerInventory)owner.getInventory(), brewResults, brewingStandBlockEntity.fuel);
            if (!event.callEvent()) {
                return;
            }
            for (int j = 0; j < 3; ++j) {
                if (j < brewResults.size()) {
                    items.set(j, CraftItemStack.asNMSCopy(brewResults.get(j)));
                }
                else {
                    items.set(j, ItemStack.EMPTY);
                }
            }
        }
        itemStack.shrink(1);
        final ItemStack craftingRemainder = itemStack.getItem().getCraftingRemainder();
        if (!craftingRemainder.isEmpty()) {
            if (itemStack.isEmpty()) {
                itemStack = craftingRemainder;
            }
            else {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), craftingRemainder);
            }
        }
        items.set(3, itemStack);
        level.levelEvent(1035, pos, 0);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items = new InternalBackedNonNullList(this.getContainerSize()));
        this.brewTime = input.getShortOr("BrewTime", (short)0);
        if (this.brewTime > 0) {
            this.ingredient = this.items.get(3).getItem();
        }
        this.fuel = input.getByteOr("Fuel", (byte)0);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putShort("BrewTime", (short)this.brewTime);
        ContainerHelper.saveAllItems(output, this.items);
        output.putByte("Fuel", (byte)this.fuel);
    }
    
    @Override
    public boolean canPlaceItem(final int index, final ItemStack stack) {
        final PotionBrewing potionBrewing = (super.level != null) ? super.level.potionBrewing() : PotionBrewing.EMPTY;
        if (index == 3) {
            return potionBrewing.isIngredient(stack);
        }
        return (index == 4) ? stack.is(ItemTags.BREWING_FUEL) : ((stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || potionBrewing.isCustomInput(stack)) && this.getItem(index).isEmpty());
    }
    
    @Override
    public int[] getSlotsForFace(final Direction side) {
        if (side == Direction.UP) {
            return BrewingStandBlockEntity.SLOTS_FOR_UP;
        }
        return (side == Direction.DOWN) ? BrewingStandBlockEntity.SLOTS_FOR_DOWN : BrewingStandBlockEntity.SLOTS_FOR_SIDES;
    }
    
    @Override
    public int getSlotMaxStackSize(final int slot) {
        return (slot == 3 || slot == 4) ? super.getSlotMaxStackSize(slot) : 1;
    }
    
    @Override
    public boolean canPlaceItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
        return this.canPlaceItem(index, stack);
    }
    
    @Override
    public boolean canTakeItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
        return index != 3 || stack.is(Items.GLASS_BOTTLE);
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int id, final Inventory player) {
        return new BrewingStandMenu(id, player, this, this.dataAccess);
    }
    
    static {
        SLOTS_FOR_UP = new int[] { 3 };
        SLOTS_FOR_DOWN = new int[] { 0, 1, 2, 3 };
        SLOTS_FOR_SIDES = new int[] { 0, 1, 2, 4 };
        DEFAULT_NAME = Component.translatable("container.brewing");
    }
}
