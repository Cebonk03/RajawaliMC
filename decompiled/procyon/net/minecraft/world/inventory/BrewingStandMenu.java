// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.Items;
import java.util.Optional;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.core.Holder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.tags.ItemTags;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryBrewer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.PotionBrewing;
import io.papermc.paper.inventory.BrewingSimpleContainerData;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.view.CraftBrewingStandView;
import net.minecraft.world.Container;
import net.minecraft.resources.Identifier;

public class BrewingStandMenu extends AbstractContainerMenu
{
    static final Identifier EMPTY_SLOT_FUEL;
    static final Identifier EMPTY_SLOT_POTION;
    private static final int BOTTLE_SLOT_START = 0;
    private static final int BOTTLE_SLOT_END = 2;
    private static final int INGREDIENT_SLOT = 3;
    private static final int FUEL_SLOT = 4;
    private static final int SLOT_COUNT = 5;
    private static final int DATA_COUNT = 2;
    private static final int INV_SLOT_START = 5;
    private static final int INV_SLOT_END = 32;
    private static final int USE_ROW_SLOT_START = 32;
    private static final int USE_ROW_SLOT_END = 41;
    private final Container brewingStand;
    public final ContainerData brewingStandData;
    private final Slot ingredientSlot;
    @Nullable
    private CraftBrewingStandView view;
    private final Inventory inventory;
    
    public BrewingStandMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(5), new BrewingSimpleContainerData());
    }
    
    public BrewingStandMenu(final int containerId, final Inventory playerInventory, final Container brewingStandContainer, final ContainerData brewingStandData) {
        super(MenuType.BREWING_STAND, containerId);
        this.view = null;
        this.inventory = playerInventory;
        AbstractContainerMenu.checkContainerSize(brewingStandContainer, 5);
        AbstractContainerMenu.checkContainerDataCount(brewingStandData, 3);
        this.brewingStand = brewingStandContainer;
        this.brewingStandData = brewingStandData;
        final PotionBrewing potionBrewing = playerInventory.player.level().potionBrewing();
        this.addSlot(new PotionSlot(brewingStandContainer, 0, 56, 51, potionBrewing));
        this.addSlot(new PotionSlot(brewingStandContainer, 1, 79, 58, potionBrewing));
        this.addSlot(new PotionSlot(brewingStandContainer, 2, 102, 51, potionBrewing));
        this.ingredientSlot = this.addSlot(new IngredientsSlot(potionBrewing, brewingStandContainer, 3, 79, 17));
        this.addSlot(new FuelSlot(brewingStandContainer, 4, 17, 17));
        this.addDataSlots(new SimpleContainerData(this, 2) {
            @Override
            public int get(final int index) {
                if (index == 0) {
                    return 400 * brewingStandData.get(index) / brewingStandData.get(2);
                }
                return brewingStandData.get(index);
            }
            
            @Override
            public void set(final int index, final int value) {
                brewingStandData.set(index, value);
            }
        });
        this.addStandardInventorySlots(playerInventory, 8, 84);
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return !super.checkReachable || this.brewingStand.stillValid(player);
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if ((slotIndex < 0 || slotIndex > 2) && slotIndex != 3 && slotIndex != 4) {
                if (FuelSlot.mayPlaceItem(itemStack)) {
                    if (this.moveItemStackTo(item, 4, 5, false) || (this.ingredientSlot.mayPlace(item) && !this.moveItemStackTo(item, 3, 4, false))) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (this.ingredientSlot.mayPlace(item)) {
                    if (!this.moveItemStackTo(item, 3, 4, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (PotionSlot.mayPlaceItem(itemStack, this.inventory.player.level().potionBrewing())) {
                    if (!this.moveItemStackTo(item, 0, 3, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotIndex >= 5 && slotIndex < 32) {
                    if (!this.moveItemStackTo(item, 32, 41, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotIndex >= 32 && slotIndex < 41) {
                    if (!this.moveItemStackTo(item, 5, 32, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (!this.moveItemStackTo(item, 5, 41, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else {
                if (!this.moveItemStackTo(item, 5, 41, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, itemStack);
            }
            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            else {
                slot.setChanged();
            }
            if (item.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, itemStack);
        }
        return itemStack;
    }
    
    public int getFuel() {
        return this.brewingStandData.get(1);
    }
    
    public int getBrewingTicks() {
        return this.brewingStandData.get(0);
    }
    
    @Override
    public CraftBrewingStandView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryBrewer inventory = new CraftInventoryBrewer(this.brewingStand);
        return this.view = new CraftBrewingStandView(this.inventory.player.getBukkitEntity(), inventory, this);
    }
    
    static {
        EMPTY_SLOT_FUEL = Identifier.withDefaultNamespace("container/slot/brewing_fuel");
        EMPTY_SLOT_POTION = Identifier.withDefaultNamespace("container/slot/potion");
    }
    
    static class FuelSlot extends Slot
    {
        public FuelSlot(final Container container, final int slot, final int x, final int y) {
            super(container, slot, x, y);
        }
        
        @Override
        public boolean mayPlace(final ItemStack stack) {
            return mayPlaceItem(stack);
        }
        
        public static boolean mayPlaceItem(final ItemStack stack) {
            return stack.is(ItemTags.BREWING_FUEL);
        }
        
        @Override
        public Identifier getNoItemIcon() {
            return BrewingStandMenu.EMPTY_SLOT_FUEL;
        }
    }
    
    static class IngredientsSlot extends Slot
    {
        private final PotionBrewing potionBrewing;
        
        public IngredientsSlot(final PotionBrewing potionBrewing, final Container container, final int slot, final int x, final int y) {
            super(container, slot, x, y);
            this.potionBrewing = potionBrewing;
        }
        
        @Override
        public boolean mayPlace(final ItemStack stack) {
            return this.potionBrewing.isIngredient(stack);
        }
    }
    
    static class PotionSlot extends Slot
    {
        private final PotionBrewing potionBrewing;
        
        public PotionSlot(final Container container, final int slot, final int x, final int y, final PotionBrewing potionBrewing) {
            super(container, slot, x, y);
            this.potionBrewing = potionBrewing;
        }
        
        @Override
        public boolean mayPlace(final ItemStack stack) {
            return mayPlaceItem(stack, this.potionBrewing);
        }
        
        @Override
        public int getMaxStackSize() {
            return 1;
        }
        
        @Override
        public void onTake(final Player player, final ItemStack stack) {
            final Optional<Holder<Potion>> optional = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion();
            if (optional.isPresent() && player instanceof ServerPlayer) {
                final ServerPlayer serverPlayer = (ServerPlayer)player;
                CriteriaTriggers.BREWED_POTION.trigger(serverPlayer, optional.get());
            }
            super.onTake(player, stack);
        }
        
        public static boolean mayPlaceItem(final ItemStack stack, final PotionBrewing potionBrewing) {
            return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || potionBrewing.isCustomInput(stack);
        }
        
        @Override
        public Identifier getNoItemIcon() {
            return BrewingStandMenu.EMPTY_SLOT_POTION;
        }
    }
}
