// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventorySmithing;
import org.bukkit.inventory.InventoryView;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.SmithingRecipe;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeType;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Objects;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.level.Level;

public class SmithingMenu extends ItemCombinerMenu
{
    public static final int TEMPLATE_SLOT = 0;
    public static final int BASE_SLOT = 1;
    public static final int ADDITIONAL_SLOT = 2;
    public static final int RESULT_SLOT = 3;
    public static final int TEMPLATE_SLOT_X_PLACEMENT = 8;
    public static final int BASE_SLOT_X_PLACEMENT = 26;
    public static final int ADDITIONAL_SLOT_X_PLACEMENT = 44;
    private static final int RESULT_SLOT_X_PLACEMENT = 98;
    public static final int SLOT_Y_PLACEMENT = 48;
    private final Level level;
    private final RecipePropertySet baseItemTest;
    private final RecipePropertySet templateItemTest;
    private final RecipePropertySet additionItemTest;
    private final DataSlot hasRecipeError;
    private CraftInventoryView bukkitEntity;
    
    public SmithingMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }
    
    public SmithingMenu(final int containerId, final Inventory playerInventory, final ContainerLevelAccess access) {
        this(containerId, playerInventory, access, playerInventory.player.level());
    }
    
    private SmithingMenu(final int containerId, final Inventory playerInventory, final ContainerLevelAccess access, final Level level) {
        super(MenuType.SMITHING, containerId, playerInventory, access, createInputSlotDefinitions(level.recipeAccess()));
        this.hasRecipeError = DataSlot.standalone();
        this.level = level;
        this.baseItemTest = level.recipeAccess().propertySet(RecipePropertySet.SMITHING_BASE);
        this.templateItemTest = level.recipeAccess().propertySet(RecipePropertySet.SMITHING_TEMPLATE);
        this.additionItemTest = level.recipeAccess().propertySet(RecipePropertySet.SMITHING_ADDITION);
        this.addDataSlot(this.hasRecipeError).set(0);
    }
    
    private static ItemCombinerMenuSlotDefinition createInputSlotDefinitions(final RecipeAccess access) {
        final RecipePropertySet recipePropertySet = access.propertySet(RecipePropertySet.SMITHING_BASE);
        final RecipePropertySet recipePropertySet2 = access.propertySet(RecipePropertySet.SMITHING_TEMPLATE);
        final RecipePropertySet recipePropertySet3 = access.propertySet(RecipePropertySet.SMITHING_ADDITION);
        final ItemCombinerMenuSlotDefinition.Builder create = ItemCombinerMenuSlotDefinition.create();
        final int slotIndex = 0;
        final int x = 8;
        final int y = 48;
        final RecipePropertySet obj = recipePropertySet2;
        Objects.requireNonNull(obj);
        final ItemCombinerMenuSlotDefinition.Builder withSlot = create.withSlot(slotIndex, x, y, obj::test);
        final int slotIndex2 = 1;
        final int x2 = 26;
        final int y2 = 48;
        final RecipePropertySet obj2 = recipePropertySet;
        Objects.requireNonNull(obj2);
        final ItemCombinerMenuSlotDefinition.Builder withSlot2 = withSlot.withSlot(slotIndex2, x2, y2, obj2::test);
        final int slotIndex3 = 2;
        final int x3 = 44;
        final int y3 = 48;
        final RecipePropertySet obj3 = recipePropertySet3;
        Objects.requireNonNull(obj3);
        return withSlot2.withSlot(slotIndex3, x3, y3, obj3::test).withResultSlot(3, 98, 48).build();
    }
    
    @Override
    protected boolean isValidBlock(final BlockState state) {
        return state.is(Blocks.SMITHING_TABLE);
    }
    
    @Override
    protected void onTake(final Player player, final ItemStack stack) {
        stack.onCraftedBy(player, stack.getCount());
        super.resultSlots.awardUsedRecipes(player, this.getRelevantItems());
        this.shrinkStackInSlot(0);
        this.shrinkStackInSlot(1);
        this.shrinkStackInSlot(2);
        super.access.execute((level, pos) -> level.levelEvent(1044, pos, 0));
    }
    
    private List<ItemStack> getRelevantItems() {
        return List.of(super.inputSlots.getItem(0), super.inputSlots.getItem(1), super.inputSlots.getItem(2));
    }
    
    private SmithingRecipeInput createRecipeInput() {
        return new SmithingRecipeInput(super.inputSlots.getItem(0), super.inputSlots.getItem(1), super.inputSlots.getItem(2));
    }
    
    private void shrinkStackInSlot(final int index) {
        final ItemStack item = super.inputSlots.getItem(index);
        if (!item.isEmpty()) {
            item.shrink(1);
            super.inputSlots.setItem(index, item);
        }
    }
    
    @Override
    public void slotsChanged(final Container inventory) {
        super.slotsChanged(inventory);
        if (this.level instanceof ServerLevel) {
            final boolean flag = this.getSlot(0).hasItem() && this.getSlot(1).hasItem() && this.getSlot(2).hasItem() && !this.getSlot(this.getResultSlot()).hasItem();
            this.hasRecipeError.set(flag ? 1 : 0);
            CraftEventFactory.callPrepareResultEvent(this, 3);
        }
    }
    
    @Override
    public void createResult() {
        final SmithingRecipeInput smithingRecipeInput = this.createRecipeInput();
        final Level level = this.level;
        Optional<RecipeHolder<SmithingRecipe>> recipeFor;
        if (level instanceof final ServerLevel serverLevel) {
            recipeFor = serverLevel.recipeAccess().getRecipeFor(RecipeType.SMITHING, smithingRecipeInput, serverLevel);
        }
        else {
            recipeFor = Optional.empty();
        }
        recipeFor.ifPresentOrElse(recipe -> {
            final ItemStack itemStack = recipe.value().assemble(smithingRecipeInput, this.level.registryAccess());
            super.resultSlots.setRecipeUsed(recipe);
            CraftEventFactory.callPrepareSmithingEvent(this.getBukkitView(), itemStack);
        }, () -> {
            super.resultSlots.setRecipeUsed(null);
            super.resultSlots.setItem(0, ItemStack.EMPTY);
        });
    }
    
    @Override
    public boolean canTakeItemForPickAll(final ItemStack stack, final Slot slot) {
        return slot.container != super.resultSlots && super.canTakeItemForPickAll(stack, slot);
    }
    
    public boolean canMoveIntoInputSlots(final ItemStack stack) {
        return (this.templateItemTest.test(stack) && !this.getSlot(0).hasItem()) || (this.baseItemTest.test(stack) && !this.getSlot(1).hasItem()) || (this.additionItemTest.test(stack) && !this.getSlot(2).hasItem());
    }
    
    public boolean hasRecipeError() {
        return this.hasRecipeError.get() > 0;
    }
    
    @Override
    public CraftInventoryView getBukkitView() {
        if (this.bukkitEntity != null) {
            return this.bukkitEntity;
        }
        final CraftInventory inventory = new CraftInventorySmithing(super.access.getLocation(), super.inputSlots, super.resultSlots);
        return this.bukkitEntity = new CraftInventoryView(super.player.getBukkitEntity(), (I)inventory, (T)this);
    }
}
