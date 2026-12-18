// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.inventory.InventoryView;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import io.papermc.paper.event.player.PlayerStonecutterRecipeSelectEvent;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.inventory.StonecuttingRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.Location;
import org.bukkit.inventory.InventoryHolder;
import java.util.function.Supplier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.inventory.StonecutterInventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryStonecutter;
import org.bukkit.entity.Player;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.view.CraftStonecutterView;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.level.Level;

public class StonecutterMenu extends AbstractContainerMenu
{
    public static final int INPUT_SLOT = 0;
    public static final int RESULT_SLOT = 1;
    private static final int INV_SLOT_START = 2;
    private static final int INV_SLOT_END = 29;
    private static final int USE_ROW_SLOT_START = 29;
    private static final int USE_ROW_SLOT_END = 38;
    private final ContainerLevelAccess access;
    final DataSlot selectedRecipeIndex;
    private final Level level;
    private SelectableRecipe.SingleInputSet<StonecutterRecipe> recipesForInput;
    private ItemStack input;
    long lastSoundTime;
    final Slot inputSlot;
    final Slot resultSlot;
    Runnable slotUpdateListener;
    public final Container container;
    final ResultContainer resultContainer;
    @Nullable
    private CraftStonecutterView view;
    private final Player player;
    
    @Override
    public CraftStonecutterView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryStonecutter inventory = new CraftInventoryStonecutter(this.container, this.resultContainer);
        return this.view = new CraftStonecutterView(this.player, inventory, this);
    }
    
    public StonecutterMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }
    
    public StonecutterMenu(final int containerId, final Inventory playerInventory, final ContainerLevelAccess access) {
        super(MenuType.STONECUTTER, containerId);
        this.selectedRecipeIndex = DataSlot.shared(new int[1], 0);
        this.recipesForInput = SelectableRecipe.SingleInputSet.empty();
        this.input = ItemStack.EMPTY;
        this.slotUpdateListener = (() -> {});
        this.view = null;
        this.access = access;
        this.level = playerInventory.player.level();
        this.container = new SimpleContainer(this.createBlockHolder(access), 1) {
            @Override
            public void setChanged() {
                super.setChanged();
                StonecutterMenu.this.slotsChanged(this);
                StonecutterMenu.this.slotUpdateListener.run();
            }
            
            @Override
            public Location getLocation() {
                return access.getLocation();
            }
        };
        this.resultContainer = new ResultContainer(this.createBlockHolder(access));
        this.inputSlot = this.addSlot(new Slot(this.container, 0, 20, 33));
        this.resultSlot = this.addSlot(new Slot(this.resultContainer, 1, 143, 33) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return false;
            }
            
            @Override
            public void onTake(final net.minecraft.world.entity.player.Player player, final ItemStack stack) {
                stack.onCraftedBy(player, stack.getCount());
                StonecutterMenu.this.resultContainer.awardUsedRecipes(player, this.getRelevantItems());
                final ItemStack itemStack = StonecutterMenu.this.inputSlot.remove(1);
                if (!itemStack.isEmpty()) {
                    StonecutterMenu.this.setupResultSlot(StonecutterMenu.this.selectedRecipeIndex.get());
                }
                access.execute((level, pos) -> {
                    final long gameTime = level.getGameTime();
                    if (StonecutterMenu.this.lastSoundTime != gameTime) {
                        level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0f, 1.0f);
                        StonecutterMenu.this.lastSoundTime = gameTime;
                    }
                    return;
                });
                super.onTake(player, stack);
            }
            
            private List<ItemStack> getRelevantItems() {
                return List.of(StonecutterMenu.this.inputSlot.getItem());
            }
        });
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.addDataSlot(this.selectedRecipeIndex);
        this.player = (Player)playerInventory.player.getBukkitEntity();
    }
    
    public int getSelectedRecipeIndex() {
        return this.selectedRecipeIndex.get();
    }
    
    public SelectableRecipe.SingleInputSet<StonecutterRecipe> getVisibleRecipes() {
        return this.recipesForInput;
    }
    
    public int getNumberOfVisibleRecipes() {
        return this.recipesForInput.size();
    }
    
    public boolean hasInputItem() {
        return this.inputSlot.hasItem() && !this.recipesForInput.isEmpty();
    }
    
    @Override
    public boolean stillValid(final net.minecraft.world.entity.player.Player player) {
        return !super.checkReachable || AbstractContainerMenu.stillValid(this.access, player, Blocks.STONECUTTER);
    }
    
    @Override
    public boolean clickMenuButton(final net.minecraft.world.entity.player.Player player, final int id) {
        if (this.selectedRecipeIndex.get() == id) {
            return false;
        }
        if (this.isValidRecipeIndex(id)) {
            int recipeIndex = id;
            this.selectedRecipeIndex.set(recipeIndex);
            this.selectedRecipeIndex.checkAndClearUpdateFlag();
            if (this.isValidRecipeIndex(id)) {
                final Optional<RecipeHolder<StonecutterRecipe>> recipe = this.recipesForInput.entries().get(id).recipe().recipe();
                if (!recipe.isEmpty()) {
                    final PlayerStonecutterRecipeSelectEvent event = new PlayerStonecutterRecipeSelectEvent((Player)player.getBukkitEntity(), ((CraftInventoryView<T, StonecutterInventory>)this.getBukkitView()).getTopInventory(), (StonecuttingRecipe)recipe.get().toBukkitRecipe());
                    if (!event.callEvent()) {
                        player.containerMenu.sendAllDataToRemote();
                        return false;
                    }
                    final Identifier key = CraftNamespacedKey.toMinecraft(event.getStonecuttingRecipe().getKey());
                    if (!recipe.get().id().identifier().equals(key)) {
                        for (int newRecipeIndex = 0; newRecipeIndex < this.recipesForInput.entries().size(); ++newRecipeIndex) {
                            if (this.recipesForInput.entries().get(newRecipeIndex).recipe().recipe().filter(r -> r.id().identifier().equals(key)).isPresent()) {
                                recipeIndex = newRecipeIndex;
                                break;
                            }
                        }
                    }
                }
            }
            player.containerMenu.sendAllDataToRemote();
            this.selectedRecipeIndex.set(recipeIndex);
            this.setupResultSlot(recipeIndex);
        }
        return true;
    }
    
    private boolean isValidRecipeIndex(final int recipeIndex) {
        return recipeIndex >= 0 && recipeIndex < this.recipesForInput.size();
    }
    
    @Override
    public void slotsChanged(final Container inventory) {
        final ItemStack item = this.inputSlot.getItem();
        if (!item.is(this.input.getItem())) {
            this.input = item.copy();
            this.setupRecipeList(item);
        }
        CraftEventFactory.callPrepareResultEvent(this, 1);
    }
    
    private void setupRecipeList(final ItemStack stack) {
        this.selectedRecipeIndex.set(-1);
        this.resultSlot.set(ItemStack.EMPTY);
        if (!stack.isEmpty()) {
            this.recipesForInput = this.level.recipeAccess().stonecutterRecipes().selectByInput(stack);
        }
        else {
            this.recipesForInput = SelectableRecipe.SingleInputSet.empty();
        }
    }
    
    void setupResultSlot(final int id) {
        Optional<RecipeHolder<StonecutterRecipe>> optional;
        if (!this.recipesForInput.isEmpty() && this.isValidRecipeIndex(id)) {
            final SelectableRecipe.SingleInputEntry<StonecutterRecipe> singleInputEntry = this.recipesForInput.entries().get(id);
            optional = singleInputEntry.recipe().recipe();
        }
        else {
            optional = Optional.empty();
        }
        optional.ifPresentOrElse(recipe -> {
            this.resultContainer.setRecipeUsed(recipe);
            this.resultSlot.set(recipe.value().assemble(new SingleRecipeInput(this.container.getItem(0)), (HolderLookup.Provider)this.level.registryAccess()));
            return;
        }, () -> {
            this.resultSlot.set(ItemStack.EMPTY);
            this.resultContainer.setRecipeUsed(null);
            return;
        });
        this.broadcastChanges();
    }
    
    @Override
    public MenuType<?> getType() {
        return MenuType.STONECUTTER;
    }
    
    public void registerUpdateListener(final Runnable listener) {
        this.slotUpdateListener = listener;
    }
    
    @Override
    public boolean canTakeItemForPickAll(final ItemStack stack, final Slot slot) {
        return slot.container != this.resultContainer && super.canTakeItemForPickAll(stack, slot);
    }
    
    @Override
    public ItemStack quickMoveStack(final net.minecraft.world.entity.player.Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            final Item item2 = item.getItem();
            itemStack = item.copy();
            if (slotIndex == 1) {
                item2.onCraftedBy(item, player);
                if (!this.moveItemStackTo(item, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, itemStack);
            }
            else if (slotIndex == 0) {
                if (!this.moveItemStackTo(item, 2, 38, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (this.level.recipeAccess().stonecutterRecipes().acceptsInput(item)) {
                if (!this.moveItemStackTo(item, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex >= 2 && slotIndex < 29) {
                if (!this.moveItemStackTo(item, 29, 38, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex >= 29 && slotIndex < 38 && !this.moveItemStackTo(item, 2, 29, false)) {
                return ItemStack.EMPTY;
            }
            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            slot.setChanged();
            if (item.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, item);
            if (slotIndex == 1) {
                player.drop(item, false);
            }
            this.broadcastChanges();
        }
        return itemStack;
    }
    
    @Override
    public void removed(final net.minecraft.world.entity.player.Player player) {
        super.removed(player);
        this.resultContainer.removeItemNoUpdate(1);
        this.access.execute((level, pos) -> this.clearContainer(player, this.container));
    }
}
