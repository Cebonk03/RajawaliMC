package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.block.BlockExpEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.FurnaceStartSmeltEvent;
import org.bukkit.inventory.CookingRecipe;
import org.jspecify.annotations.Nullable;

public abstract class AbstractFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, RecipeCraftingHolder, StackedContentsCompatible {
   protected static final int SLOT_INPUT = 0;
   protected static final int SLOT_FUEL = 1;
   protected static final int SLOT_RESULT = 2;
   public static final int DATA_LIT_TIME = 0;
   private static final int[] SLOTS_FOR_UP = new int[]{0};
   private static final int[] SLOTS_FOR_DOWN = new int[]{2, 1};
   private static final int[] SLOTS_FOR_SIDES = new int[]{1};
   public static final int DATA_LIT_DURATION = 1;
   public static final int DATA_COOKING_PROGRESS = 2;
   public static final int DATA_COOKING_TOTAL_TIME = 3;
   public static final int NUM_DATA_VALUES = 4;
   public static final int BURN_TIME_STANDARD = 200;
   public static final int BURN_COOL_SPEED = 2;
   private static final Codec<Map<ResourceKey<Recipe<?>>, Integer>> RECIPES_USED_CODEC = Codec.unboundedMap(Recipe.KEY_CODEC, Codec.INT);
   private static final short DEFAULT_COOKING_TIMER = 0;
   private static final short DEFAULT_COOKING_TOTAL_TIME = 0;
   private static final short DEFAULT_LIT_TIME_REMAINING = 0;
   private static final short DEFAULT_LIT_TOTAL_TIME = 0;
   protected NonNullList<ItemStack> items = new InternalBackedNonNullList(3);
   public int litTimeRemaining;
   int litTotalTime;
   public int cookingTimer;
   public int cookingTotalTime;
   protected final ContainerData dataAccess = new ContainerData() {
      @Override
      public int get(int index) {
         switch (index) {
            case 0:
               return AbstractFurnaceBlockEntity.this.litTimeRemaining;
            case 1:
               return AbstractFurnaceBlockEntity.this.litTotalTime;
            case 2:
               return AbstractFurnaceBlockEntity.this.cookingTimer;
            case 3:
               return AbstractFurnaceBlockEntity.this.cookingTotalTime;
            default:
               return 0;
         }
      }

      @Override
      public void set(int index, int value) {
         switch (index) {
            case 0:
               AbstractFurnaceBlockEntity.this.litTimeRemaining = value;
               break;
            case 1:
               AbstractFurnaceBlockEntity.this.litTotalTime = value;
               break;
            case 2:
               AbstractFurnaceBlockEntity.this.cookingTimer = value;
               break;
            case 3:
               AbstractFurnaceBlockEntity.this.cookingTotalTime = value;
         }
      }

      @Override
      public int getCount() {
         return 4;
      }
   };
   public final Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> recipesUsed = new Reference2IntOpenHashMap<>();
   private final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> quickCheck;
   public final RecipeType<? extends AbstractCookingRecipe> recipeType;
   public double cookSpeedMultiplier = 1.0;
   private int maxStack = 99;
   public List<HumanEntity> transaction = new ArrayList<>();

   protected AbstractFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, RecipeType<? extends AbstractCookingRecipe> recipeType) {
      super(type, pos, blockState);
      this.quickCheck = RecipeManager.createCheck(recipeType);
      this.recipeType = recipeType;
   }

   @Override
   public List<ItemStack> getContents() {
      return this.items;
   }

   @Override
   public void onOpen(CraftHumanEntity player) {
      this.transaction.add(player);
   }

   @Override
   public void onClose(CraftHumanEntity player) {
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
   public void setMaxStackSize(int size) {
      this.maxStack = size;
   }

   private boolean isLit() {
      return this.litTimeRemaining > 0;
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.items = new InternalBackedNonNullList(this.getContainerSize());
      ContainerHelper.loadAllItems(input, this.items);
      this.cookingTimer = input.getShortOr("cooking_time_spent", (short)0);
      this.cookingTotalTime = input.getShortOr("cooking_total_time", (short)0);
      this.litTimeRemaining = input.getShortOr("lit_time_remaining", (short)0);
      this.litTotalTime = input.getShortOr("lit_total_time", (short)0);
      this.recipesUsed.clear();
      this.recipesUsed.putAll(input.read("RecipesUsed", RECIPES_USED_CODEC).orElse(Map.of()));
      this.cookSpeedMultiplier = input.getDoubleOr("Paper.CookSpeedMultiplier", UniverseConfig.cookSpeedMultiplier);
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      output.putShort("cooking_time_spent", (short)this.cookingTimer);
      output.putShort("cooking_total_time", (short)this.cookingTotalTime);
      output.putShort("lit_time_remaining", (short)this.litTimeRemaining);
      output.putShort("lit_total_time", (short)this.litTotalTime);
      output.putDouble("Paper.CookSpeedMultiplier", this.cookSpeedMultiplier);
      ContainerHelper.saveAllItems(output, this.items);
      output.store("RecipesUsed", RECIPES_USED_CODEC, this.recipesUsed);
   }

   public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity furnace) {
      boolean isLit = furnace.isLit();
      boolean flag = false;
      if (furnace.isLit()) {
         furnace.litTimeRemaining--;
      }

      ItemStack itemStack = furnace.items.get(1);
      ItemStack itemStack1 = furnace.items.get(0);
      boolean flag1 = !itemStack1.isEmpty();
      boolean flag2 = !itemStack.isEmpty();
      if (furnace.isLit() || flag2 && flag1) {
         SingleRecipeInput singleRecipeInput = new SingleRecipeInput(itemStack1);
         RecipeHolder<? extends AbstractCookingRecipe> recipeHolder;
         if (flag1) {
            recipeHolder = furnace.quickCheck.getRecipeFor(singleRecipeInput, level).orElse(null);
         } else {
            recipeHolder = null;
         }

         int maxStackSize = furnace.getMaxStackSize();
         if (!furnace.isLit() && canBurn(level.registryAccess(), recipeHolder, singleRecipeInput, furnace.items, maxStackSize)) {
            CraftItemStack fuel = CraftItemStack.asCraftMirror(itemStack);
            FurnaceBurnEvent furnaceBurnEvent = new FurnaceBurnEvent(CraftBlock.at(level, pos), fuel, furnace.getBurnDuration(level.fuelValues(), itemStack));
            if (!furnaceBurnEvent.callEvent()) {
               return;
            }

            furnace.litTimeRemaining = furnaceBurnEvent.getBurnTime();
            furnace.litTotalTime = furnace.litTimeRemaining;
            if (furnace.isLit() && furnaceBurnEvent.isBurning()) {
               flag = true;
               if (flag2 && furnaceBurnEvent.willConsumeFuel()) {
                  Item item = itemStack.getItem();
                  itemStack.shrink(1);
                  if (itemStack.isEmpty()) {
                     furnace.items.set(1, item.getCraftingRemainder());
                  }
               }
            }
         }

         if (furnace.isLit() && canBurn(level.registryAccess(), recipeHolder, singleRecipeInput, furnace.items, maxStackSize)) {
            if (recipeHolder != null && furnace.cookingTimer == 0) {
               CraftItemStack source = CraftItemStack.asCraftMirror(furnace.items.get(0));
               CookingRecipe<?> recipe = (CookingRecipe<?>)recipeHolder.toBukkitRecipe();
               FurnaceStartSmeltEvent event = new FurnaceStartSmeltEvent(
                  CraftBlock.at(level, pos), source, recipe, getTotalCookTime(level, furnace, furnace.recipeType, furnace.cookSpeedMultiplier)
               );
               event.callEvent();
               furnace.cookingTotalTime = event.getTotalCookTime();
            }

            furnace.cookingTimer++;
            if (furnace.cookingTimer >= furnace.cookingTotalTime) {
               furnace.cookingTimer = 0;
               furnace.cookingTotalTime = getTotalCookTime(level, furnace, furnace.recipeType, furnace.cookSpeedMultiplier);
               if (burn(level.registryAccess(), recipeHolder, singleRecipeInput, furnace.items, maxStackSize, level, furnace.worldPosition)) {
                  furnace.setRecipeUsed(recipeHolder);
               }

               flag = true;
            }
         } else {
            furnace.cookingTimer = 0;
         }
      } else if (!furnace.isLit() && furnace.cookingTimer > 0) {
         furnace.cookingTimer = Mth.clamp(furnace.cookingTimer - 2, 0, furnace.cookingTotalTime);
      }

      if (isLit != furnace.isLit()) {
         flag = true;
         state = state.setValue(AbstractFurnaceBlock.LIT, furnace.isLit());
         level.setBlock(pos, state, 3);
      }

      if (flag) {
         setChanged(level, pos, state);
      }
   }

   private static boolean canBurn(
      RegistryAccess registryAccess,
      @Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe,
      SingleRecipeInput recipeInput,
      NonNullList<ItemStack> items,
      int maxStackSize
   ) {
      if (recipe != null && !items.get(0).isEmpty()) {
         ItemStack itemStack = recipe.value().assemble(recipeInput, registryAccess);
         if (itemStack.isEmpty()) {
            return false;
         }

         ItemStack itemStack1 = items.get(2);
         return itemStack1.isEmpty()
            || ItemStack.isSameItemSameComponents(itemStack1, itemStack)
               && (
                  itemStack1.getCount() < maxStackSize && itemStack1.getCount() < itemStack1.getMaxStackSize()
                     || itemStack1.getCount() < itemStack.getMaxStackSize()
               );
      } else {
         return false;
      }
   }

   private static boolean burn(
      RegistryAccess registryAccess,
      @Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe,
      SingleRecipeInput recipeInput,
      NonNullList<ItemStack> items,
      int maxStackSize,
      Level level,
      BlockPos blockPos
   ) {
      if (recipe != null && canBurn(registryAccess, recipe, recipeInput, items, maxStackSize)) {
         ItemStack itemStack = items.get(0);
         ItemStack ingredient = itemStack;
         ItemStack itemStack1 = recipe.value().assemble(recipeInput, registryAccess);
         ItemStack result = itemStack1;
         ItemStack itemStack2 = items.get(2);
         ItemStack existingResults = itemStack2;
         CraftItemStack apiIngredient = CraftItemStack.asCraftMirror(ingredient);
         org.bukkit.inventory.ItemStack apiResult = CraftItemStack.asBukkitCopy(result);
         FurnaceSmeltEvent furnaceSmeltEvent = new FurnaceSmeltEvent(
            CraftBlock.at(level, blockPos), apiIngredient, apiResult, (CookingRecipe<?>)recipe.toBukkitRecipe()
         );
         if (!furnaceSmeltEvent.callEvent()) {
            return false;
         }

         apiResult = furnaceSmeltEvent.getResult();
         result = CraftItemStack.asNMSCopy(apiResult);
         if (!result.isEmpty()) {
            if (existingResults.isEmpty()) {
               items.set(2, result.copy());
            } else {
               if (!CraftItemStack.asCraftMirror(existingResults).isSimilar(apiResult)) {
                  return false;
               }

               existingResults.grow(result.getCount());
            }
         }

         if (itemStack.is(Blocks.WET_SPONGE.asItem())) {
            ItemStack furnaceItem = items.get(1);
            if (!furnaceItem.isEmpty() && furnaceItem.is(Items.BUCKET)) {
               items.set(1, new ItemStack(Items.WATER_BUCKET));
            }
         }

         itemStack.shrink(1);
         return true;
      } else {
         return false;
      }
   }

   protected int getBurnDuration(FuelValues fuelValues, ItemStack stack) {
      return fuelValues.burnDuration(stack);
   }

   public static int getTotalCookTime(
      @Nullable ServerLevel level, AbstractFurnaceBlockEntity furnace, RecipeType<? extends AbstractCookingRecipe> recipeType, double cookSpeedMultiplier
   ) {
      SingleRecipeInput singleRecipeInput = new SingleRecipeInput(furnace.getItem(0));
      int cookTime = level != null
         ? furnace.quickCheck.getRecipeFor(singleRecipeInput, level).map(recipeHolder -> recipeHolder.value().cookingTime()).orElse(200)
         : MinecraftServer.getServer()
            .getRecipeManager()
            .getRecipeFor(recipeType, singleRecipeInput, level)
            .map(recipeHolder -> recipeHolder.value().cookingTime())
            .orElse(200);
      return (int)Math.ceil(cookTime / cookSpeedMultiplier);
   }

   @Override
   public int[] getSlotsForFace(Direction side) {
      if (side == Direction.DOWN) {
         return SLOTS_FOR_DOWN;
      } else {
         return side == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
      }
   }

   @Override
   public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
      return this.canPlaceItem(index, stack);
   }

   @Override
   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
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
   protected void setItems(NonNullList<ItemStack> items) {
      this.items = items;
   }

   @Override
   public void setItem(int index, ItemStack stack) {
      ItemStack itemStack = this.items.get(index);
      boolean flag = !stack.isEmpty() && ItemStack.isSameItemSameComponents(itemStack, stack);
      this.items.set(index, stack);
      stack.limitSize(this.getMaxStackSize(stack));
      if (index == 0 && !flag && super.level instanceof ServerLevel serverLevel) {
         this.cookingTotalTime = getTotalCookTime(serverLevel, this, this.recipeType, this.cookSpeedMultiplier);
         this.cookingTimer = 0;
         this.setChanged();
      }
   }

   @Override
   public boolean canPlaceItem(int index, ItemStack stack) {
      if (index == 2) {
         return false;
      }

      if (index != 1) {
         return true;
      }

      ItemStack itemStack = this.items.get(1);
      return super.level.fuelValues().isFuel(stack) || stack.is(Items.BUCKET) && !itemStack.is(Items.BUCKET);
   }

   @Override
   public void setRecipeUsed(@Nullable RecipeHolder<?> recipe) {
      if (recipe != null) {
         ResourceKey<Recipe<?>> resourceKey = recipe.id();
         this.recipesUsed.addTo(resourceKey, 1);
      }
   }

   @Override
   public @Nullable RecipeHolder<?> getRecipeUsed() {
      return null;
   }

   @Override
   public void awardUsedRecipes(Player player, List<ItemStack> items) {
   }

   public void awardUsedRecipesAndPopExperience(ServerPlayer player, ItemStack itemstack, int amount) {
      List<RecipeHolder<?>> recipesToAwardAndPopExperience = this.getRecipesToAwardAndPopExperience(
         player.level(), player.position(), super.worldPosition, player, itemstack, amount
      );
      player.awardRecipes(recipesToAwardAndPopExperience);

      for (RecipeHolder<?> recipeHolder : recipesToAwardAndPopExperience) {
         player.triggerRecipeCrafted(recipeHolder, this.items);
      }

      this.recipesUsed.clear();
   }

   public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(ServerLevel level, Vec3 popVec) {
      return this.getRecipesToAwardAndPopExperience(level, popVec, super.worldPosition, null, null, 0);
   }

   public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(
      ServerLevel level, Vec3 popVec, BlockPos blockPos, ServerPlayer serverPlayer, ItemStack itemStack, int amount
   ) {
      List<RecipeHolder<?>> list = Lists.newArrayList();

      for (Reference2IntMap.Entry<ResourceKey<Recipe<?>>> entry : this.recipesUsed.reference2IntEntrySet()) {
         level.recipeAccess()
            .byKey(entry.getKey())
            .ifPresent(
               recipeHolder -> {
                  if (recipeHolder.value() instanceof AbstractCookingRecipe) {
                     list.add((RecipeHolder<?>)recipeHolder);
                     createExperience(
                        level,
                        popVec,
                        entry.getIntValue(),
                        ((AbstractCookingRecipe)recipeHolder.value()).experience(),
                        blockPos,
                        serverPlayer,
                        itemStack,
                        amount
                     );
                  }
               }
            );
      }

      return list;
   }

   private static void createExperience(
      ServerLevel level, Vec3 popVec, int recipeIndex, float experience, BlockPos blockPos, ServerPlayer serverPlayer, ItemStack itemStack, int amount
   ) {
      int floor = Mth.floor(recipeIndex * experience);
      float fraction = Mth.frac(recipeIndex * experience);
      if (fraction != 0.0F && level.random.nextFloat() < fraction) {
         floor++;
      }

      BlockExpEvent event;
      if (amount != 0) {
         event = new FurnaceExtractEvent(
            serverPlayer.getBukkitEntity(), CraftBlock.at(level, blockPos), CraftItemType.minecraftToBukkit(itemStack.getItem()), amount, floor
         );
      } else {
         event = new BlockExpEvent(CraftBlock.at(level, blockPos), floor);
      }

      event.callEvent();
      floor = event.getExpToDrop();
      ExperienceOrb.awardWithDirection(level, popVec, Vec3.ZERO, floor, org.bukkit.entity.ExperienceOrb.SpawnReason.FURNACE, serverPlayer, null);
   }

   @Override
   public void fillStackedContents(StackedItemContents stackedContents) {
      stackedContents.accountStack(this.items.get(0));
      stackedContents.accountStack(this.items.get(2));

      for (ItemStack itemStack : this.items) {
         stackedContents.accountStack(itemStack);
      }
   }

   @Override
   public void preRemoveSideEffects(BlockPos pos, BlockState state) {
      super.preRemoveSideEffects(pos, state);
      if (super.level instanceof ServerLevel serverLevel) {
         this.getRecipesToAwardAndPopExperience(serverLevel, Vec3.atCenterOf(pos));
      }
   }
}
