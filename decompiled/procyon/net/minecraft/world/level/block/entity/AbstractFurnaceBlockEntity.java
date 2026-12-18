// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.event.block.BlockExpEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import com.google.common.collect.Lists;
import net.minecraft.world.phys.Vec3;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.bukkit.event.inventory.FurnaceStartSmeltEvent;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.block.Block;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueInput;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import com.mojang.serialization.Codec;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.WorldlyContainer;

public abstract class AbstractFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, RecipeCraftingHolder, StackedContentsCompatible
{
    protected static final int SLOT_INPUT = 0;
    protected static final int SLOT_FUEL = 1;
    protected static final int SLOT_RESULT = 2;
    public static final int DATA_LIT_TIME = 0;
    private static final int[] SLOTS_FOR_UP;
    private static final int[] SLOTS_FOR_DOWN;
    private static final int[] SLOTS_FOR_SIDES;
    public static final int DATA_LIT_DURATION = 1;
    public static final int DATA_COOKING_PROGRESS = 2;
    public static final int DATA_COOKING_TOTAL_TIME = 3;
    public static final int NUM_DATA_VALUES = 4;
    public static final int BURN_TIME_STANDARD = 200;
    public static final int BURN_COOL_SPEED = 2;
    private static final Codec<Map<ResourceKey<Recipe<?>>, Integer>> RECIPES_USED_CODEC;
    private static final short DEFAULT_COOKING_TIMER = 0;
    private static final short DEFAULT_COOKING_TOTAL_TIME = 0;
    private static final short DEFAULT_LIT_TIME_REMAINING = 0;
    private static final short DEFAULT_LIT_TOTAL_TIME = 0;
    protected NonNullList<ItemStack> items;
    public int litTimeRemaining;
    int litTotalTime;
    public int cookingTimer;
    public int cookingTotalTime;
    protected final ContainerData dataAccess;
    public final Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> recipesUsed;
    private final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> quickCheck;
    public final RecipeType<? extends AbstractCookingRecipe> recipeType;
    public double cookSpeedMultiplier;
    private int maxStack;
    public List<HumanEntity> transaction;
    
    protected AbstractFurnaceBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState blockState, final RecipeType<? extends AbstractCookingRecipe> recipeType) {
        super(type, pos, blockState);
        this.items = new InternalBackedNonNullList(3);
        this.dataAccess = new ContainerData() {
            @Override
            public int get(final int index) {
                switch (index) {
                    case 0: {
                        return AbstractFurnaceBlockEntity.this.litTimeRemaining;
                    }
                    case 1: {
                        return AbstractFurnaceBlockEntity.this.litTotalTime;
                    }
                    case 2: {
                        return AbstractFurnaceBlockEntity.this.cookingTimer;
                    }
                    case 3: {
                        return AbstractFurnaceBlockEntity.this.cookingTotalTime;
                    }
                    default: {
                        return 0;
                    }
                }
            }
            
            @Override
            public void set(final int index, final int value) {
                switch (index) {
                    case 0: {
                        AbstractFurnaceBlockEntity.this.litTimeRemaining = value;
                        break;
                    }
                    case 1: {
                        AbstractFurnaceBlockEntity.this.litTotalTime = value;
                        break;
                    }
                    case 2: {
                        AbstractFurnaceBlockEntity.this.cookingTimer = value;
                        break;
                    }
                    case 3: {
                        AbstractFurnaceBlockEntity.this.cookingTotalTime = value;
                        break;
                    }
                }
            }
            
            @Override
            public int getCount() {
                return 4;
            }
        };
        this.recipesUsed = new Reference2IntOpenHashMap<ResourceKey<Recipe<?>>>();
        this.cookSpeedMultiplier = 1.0;
        this.maxStack = 99;
        this.transaction = new ArrayList<HumanEntity>();
        this.quickCheck = RecipeManager.createCheck(recipeType);
        this.recipeType = recipeType;
    }
    
    @Override
    public List<ItemStack> getContents() {
        return this.items;
    }
    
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
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    private boolean isLit() {
        return this.litTimeRemaining > 0;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items = new InternalBackedNonNullList(this.getContainerSize()));
        this.cookingTimer = input.getShortOr("cooking_time_spent", (short)0);
        this.cookingTotalTime = input.getShortOr("cooking_total_time", (short)0);
        this.litTimeRemaining = input.getShortOr("lit_time_remaining", (short)0);
        this.litTotalTime = input.getShortOr("lit_total_time", (short)0);
        this.recipesUsed.clear();
        this.recipesUsed.putAll(input.read("RecipesUsed", AbstractFurnaceBlockEntity.RECIPES_USED_CODEC).orElse(Map.of()));
        this.cookSpeedMultiplier = input.getDoubleOr("Paper.CookSpeedMultiplier", UniverseConfig.cookSpeedMultiplier);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putShort("cooking_time_spent", (short)this.cookingTimer);
        output.putShort("cooking_total_time", (short)this.cookingTotalTime);
        output.putShort("lit_time_remaining", (short)this.litTimeRemaining);
        output.putShort("lit_total_time", (short)this.litTotalTime);
        output.putDouble("Paper.CookSpeedMultiplier", this.cookSpeedMultiplier);
        ContainerHelper.saveAllItems(output, this.items);
        output.store("RecipesUsed", AbstractFurnaceBlockEntity.RECIPES_USED_CODEC, this.recipesUsed);
    }
    
    public static void serverTick(final ServerLevel level, final BlockPos pos, BlockState state, final AbstractFurnaceBlockEntity furnace) {
        final boolean isLit = furnace.isLit();
        boolean flag = false;
        if (furnace.isLit()) {
            --furnace.litTimeRemaining;
        }
        final ItemStack itemStack = furnace.items.get(1);
        final ItemStack itemStack2 = furnace.items.get(0);
        final boolean flag2 = !itemStack2.isEmpty();
        final boolean flag3 = !itemStack.isEmpty();
        if (furnace.isLit() || (flag3 && flag2)) {
            final SingleRecipeInput singleRecipeInput = new SingleRecipeInput(itemStack2);
            RecipeHolder<? extends AbstractCookingRecipe> recipeHolder;
            if (flag2) {
                recipeHolder = furnace.quickCheck.getRecipeFor(singleRecipeInput, level).orElse(null);
            }
            else {
                recipeHolder = null;
            }
            final int maxStackSize = furnace.getMaxStackSize();
            if (!furnace.isLit() && canBurn(level.registryAccess(), recipeHolder, singleRecipeInput, furnace.items, maxStackSize)) {
                final CraftItemStack fuel = CraftItemStack.asCraftMirror(itemStack);
                final FurnaceBurnEvent furnaceBurnEvent = new FurnaceBurnEvent(CraftBlock.at(level, pos), fuel, furnace.getBurnDuration(level.fuelValues(), itemStack));
                if (!furnaceBurnEvent.callEvent()) {
                    return;
                }
                furnace.litTimeRemaining = furnaceBurnEvent.getBurnTime();
                furnace.litTotalTime = furnace.litTimeRemaining;
                if (furnace.isLit() && furnaceBurnEvent.isBurning()) {
                    flag = true;
                    if (flag3 && furnaceBurnEvent.willConsumeFuel()) {
                        final Item item = itemStack.getItem();
                        itemStack.shrink(1);
                        if (itemStack.isEmpty()) {
                            furnace.items.set(1, item.getCraftingRemainder());
                        }
                    }
                }
            }
            if (furnace.isLit() && canBurn(level.registryAccess(), recipeHolder, singleRecipeInput, furnace.items, maxStackSize)) {
                if (recipeHolder != null && furnace.cookingTimer == 0) {
                    final CraftItemStack source = CraftItemStack.asCraftMirror(furnace.items.get(0));
                    final CookingRecipe<?> recipe = (CookingRecipe<?>)recipeHolder.toBukkitRecipe();
                    final FurnaceStartSmeltEvent event = new FurnaceStartSmeltEvent(CraftBlock.at(level, pos), source, recipe, getTotalCookTime(level, furnace, furnace.recipeType, furnace.cookSpeedMultiplier));
                    event.callEvent();
                    furnace.cookingTotalTime = event.getTotalCookTime();
                }
                ++furnace.cookingTimer;
                if (furnace.cookingTimer >= furnace.cookingTotalTime) {
                    furnace.cookingTimer = 0;
                    furnace.cookingTotalTime = getTotalCookTime(level, furnace, furnace.recipeType, furnace.cookSpeedMultiplier);
                    if (burn(level.registryAccess(), recipeHolder, singleRecipeInput, furnace.items, maxStackSize, level, furnace.worldPosition)) {
                        furnace.setRecipeUsed(recipeHolder);
                    }
                    flag = true;
                }
            }
            else {
                furnace.cookingTimer = 0;
            }
        }
        else if (!furnace.isLit() && furnace.cookingTimer > 0) {
            furnace.cookingTimer = Mth.clamp(furnace.cookingTimer - 2, 0, furnace.cookingTotalTime);
        }
        if (isLit != furnace.isLit()) {
            flag = true;
            state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)AbstractFurnaceBlock.LIT, furnace.isLit());
            level.setBlock(pos, state, 3);
        }
        if (flag) {
            BlockEntity.setChanged(level, pos, state);
        }
    }
    
    private static boolean canBurn(final RegistryAccess registryAccess, final RecipeHolder<? extends AbstractCookingRecipe> recipe, final SingleRecipeInput recipeInput, final NonNullList<ItemStack> items, final int maxStackSize) {
        if (recipe == null || items.get(0).isEmpty()) {
            return false;
        }
        final ItemStack itemStack = ((AbstractCookingRecipe)recipe.value()).assemble(recipeInput, (HolderLookup.Provider)registryAccess);
        if (itemStack.isEmpty()) {
            return false;
        }
        final ItemStack itemStack2 = items.get(2);
        return itemStack2.isEmpty() || (ItemStack.isSameItemSameComponents(itemStack2, itemStack) && ((itemStack2.getCount() < maxStackSize && itemStack2.getCount() < itemStack2.getMaxStackSize()) || itemStack2.getCount() < itemStack.getMaxStackSize()));
    }
    
    private static boolean burn(final RegistryAccess registryAccess, final RecipeHolder<? extends AbstractCookingRecipe> recipe, final SingleRecipeInput recipeInput, final NonNullList<ItemStack> items, final int maxStackSize, final Level level, final BlockPos blockPos) {
        if (recipe == null || !canBurn(registryAccess, recipe, recipeInput, items, maxStackSize)) {
            return false;
        }
        final ItemStack ingredient;
        final ItemStack itemStack = ingredient = items.get(0);
        ItemStack result;
        ItemStack itemStack2 = result = ((AbstractCookingRecipe)recipe.value()).assemble(recipeInput, (HolderLookup.Provider)registryAccess);
        final ItemStack existingResults;
        final ItemStack itemStack3 = existingResults = items.get(2);
        final CraftItemStack apiIngredient = CraftItemStack.asCraftMirror(ingredient);
        org.bukkit.inventory.ItemStack apiResult = CraftItemStack.asBukkitCopy(result);
        final FurnaceSmeltEvent furnaceSmeltEvent = new FurnaceSmeltEvent(CraftBlock.at(level, blockPos), apiIngredient, apiResult, (CookingRecipe<?>)recipe.toBukkitRecipe());
        if (!furnaceSmeltEvent.callEvent()) {
            return false;
        }
        apiResult = furnaceSmeltEvent.getResult();
        result = (itemStack2 = CraftItemStack.asNMSCopy(apiResult));
        if (!result.isEmpty()) {
            if (existingResults.isEmpty()) {
                items.set(2, result.copy());
            }
            else {
                if (!CraftItemStack.asCraftMirror(existingResults).isSimilar(apiResult)) {
                    return false;
                }
                existingResults.grow(result.getCount());
            }
        }
        if (itemStack.is(Blocks.WET_SPONGE.asItem())) {
            final ItemStack furnaceItem = items.get(1);
            if (!furnaceItem.isEmpty() && furnaceItem.is(Items.BUCKET)) {
                items.set(1, new ItemStack(Items.WATER_BUCKET));
            }
        }
        itemStack.shrink(1);
        return true;
    }
    
    protected int getBurnDuration(final FuelValues fuelValues, final ItemStack stack) {
        return fuelValues.burnDuration(stack);
    }
    
    public static int getTotalCookTime(final ServerLevel level, final AbstractFurnaceBlockEntity furnace, final RecipeType<? extends AbstractCookingRecipe> recipeType, final double cookSpeedMultiplier) {
        final SingleRecipeInput singleRecipeInput = new SingleRecipeInput(furnace.getItem(0));
        final int cookTime = (level != null) ? furnace.quickCheck.getRecipeFor(singleRecipeInput, level).map(recipeHolder -> recipeHolder.value().cookingTime()).orElse(200) : MinecraftServer.getServer().getRecipeManager().getRecipeFor(recipeType, singleRecipeInput, level).map(recipeHolder -> recipeHolder.value().cookingTime()).orElse(200);
        return (int)Math.ceil(cookTime / cookSpeedMultiplier);
    }
    
    @Override
    public int[] getSlotsForFace(final Direction side) {
        if (side == Direction.DOWN) {
            return AbstractFurnaceBlockEntity.SLOTS_FOR_DOWN;
        }
        return (side == Direction.UP) ? AbstractFurnaceBlockEntity.SLOTS_FOR_UP : AbstractFurnaceBlockEntity.SLOTS_FOR_SIDES;
    }
    
    @Override
    public boolean canPlaceItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
        return this.canPlaceItem(index, stack);
    }
    
    @Override
    public boolean canTakeItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
        return direction != Direction.DOWN || index != 1 || stack.is(Items.WATER_BUCKET) || stack.is(Items.BUCKET);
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
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        final ItemStack itemStack = this.items.get(index);
        final boolean flag = !stack.isEmpty() && ItemStack.isSameItemSameComponents(itemStack, stack);
        this.items.set(index, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        if (index == 0 && !flag) {
            final Level level = super.level;
            if (level instanceof final ServerLevel serverLevel) {
                this.cookingTotalTime = getTotalCookTime(serverLevel, this, this.recipeType, this.cookSpeedMultiplier);
                this.cookingTimer = 0;
                this.setChanged();
            }
        }
    }
    
    @Override
    public boolean canPlaceItem(final int index, final ItemStack stack) {
        if (index == 2) {
            return false;
        }
        if (index != 1) {
            return true;
        }
        final ItemStack itemStack = this.items.get(1);
        return super.level.fuelValues().isFuel(stack) || (stack.is(Items.BUCKET) && !itemStack.is(Items.BUCKET));
    }
    
    @Override
    public void setRecipeUsed(final RecipeHolder<?> recipe) {
        if (recipe != null) {
            final ResourceKey<Recipe<?>> resourceKey = recipe.id();
            this.recipesUsed.addTo(resourceKey, 1);
        }
    }
    
    @Override
    public RecipeHolder<?> getRecipeUsed() {
        return null;
    }
    
    @Override
    public void awardUsedRecipes(final Player player, final List<ItemStack> items) {
    }
    
    public void awardUsedRecipesAndPopExperience(final ServerPlayer player, final ItemStack itemstack, final int amount) {
        final List<RecipeHolder<?>> recipesToAwardAndPopExperience = this.getRecipesToAwardAndPopExperience(player.level(), player.position(), super.worldPosition, player, itemstack, amount);
        player.awardRecipes(recipesToAwardAndPopExperience);
        for (final RecipeHolder<?> recipeHolder : recipesToAwardAndPopExperience) {
            player.triggerRecipeCrafted(recipeHolder, this.items);
        }
        this.recipesUsed.clear();
    }
    
    public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(final ServerLevel level, final Vec3 popVec) {
        return this.getRecipesToAwardAndPopExperience(level, popVec, super.worldPosition, null, null, 0);
    }
    
    public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(final ServerLevel level, final Vec3 popVec, final BlockPos blockPos, final ServerPlayer serverPlayer, final ItemStack itemStack, final int amount) {
        final List<RecipeHolder<?>> list = (List<RecipeHolder<?>>)Lists.newArrayList();
        for (final Reference2IntMap.Entry<ResourceKey<Recipe<?>>> entry : this.recipesUsed.reference2IntEntrySet()) {
            level.recipeAccess().byKey(entry.getKey()).ifPresent(recipeHolder -> {
                if (!(recipeHolder.value() instanceof AbstractCookingRecipe)) {
                    return;
                }
                else {
                    list.add(recipeHolder);
                    createExperience(level, popVec, entry.getIntValue(), recipeHolder.value().experience(), blockPos, serverPlayer, itemStack, amount);
                    return;
                }
            });
        }
        return list;
    }
    
    private static void createExperience(final ServerLevel level, final Vec3 popVec, final int recipeIndex, final float experience, final BlockPos blockPos, final ServerPlayer serverPlayer, final ItemStack itemStack, final int amount) {
        int floor = Mth.floor(recipeIndex * experience);
        final float fraction = Mth.frac(recipeIndex * experience);
        if (fraction != 0.0f && level.random.nextFloat() < fraction) {
            ++floor;
        }
        BlockExpEvent event;
        if (amount != 0) {
            event = new FurnaceExtractEvent(serverPlayer.getBukkitEntity(), CraftBlock.at(level, blockPos), CraftItemType.minecraftToBukkit(itemStack.getItem()), amount, floor);
        }
        else {
            event = new BlockExpEvent(CraftBlock.at(level, blockPos), floor);
        }
        event.callEvent();
        floor = event.getExpToDrop();
        net.minecraft.world.entity.ExperienceOrb.awardWithDirection(level, popVec, Vec3.ZERO, floor, ExperienceOrb.SpawnReason.FURNACE, serverPlayer, null);
    }
    
    @Override
    public void fillStackedContents(final StackedItemContents stackedContents) {
        stackedContents.accountStack(this.items.get(0));
        stackedContents.accountStack(this.items.get(2));
        for (final ItemStack itemStack : this.items) {
            stackedContents.accountStack(itemStack);
        }
    }
    
    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        super.preRemoveSideEffects(pos, state);
        final Level level = super.level;
        if (level instanceof final ServerLevel serverLevel) {
            this.getRecipesToAwardAndPopExperience(serverLevel, Vec3.atCenterOf(pos));
        }
    }
    
    static {
        SLOTS_FOR_UP = new int[] { 0 };
        SLOTS_FOR_DOWN = new int[] { 2, 1 };
        SLOTS_FOR_SIDES = new int[] { 1 };
        RECIPES_USED_CODEC = Codec.unboundedMap(Recipe.KEY_CODEC, Codec.INT);
    }
}
