// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import java.util.concurrent.CompletionStage;
import java.util.HashSet;
import net.minecraft.advancements.criterion.ImpossibleTrigger;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import java.util.Set;
import java.util.ArrayList;
import com.google.common.collect.Sets;
import net.minecraft.data.CachedOutput;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Function;
import java.util.Arrays;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.MinMaxBounds;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.criterion.EnterBlockTrigger;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraft.world.level.block.Block;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.item.HoneycombItem;
import com.google.common.collect.BiMap;
import net.minecraft.resources.Identifier;
import java.util.stream.Stream;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import java.util.Iterator;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import java.util.List;
import net.minecraft.advancements.Criterion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.data.BlockFamilies;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamily;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;

public abstract class RecipeProvider
{
    protected final HolderLookup.Provider registries;
    private final HolderGetter<Item> items;
    protected final RecipeOutput output;
    private static final Map<BlockFamily.Variant, FamilyRecipeProvider> SHAPE_BUILDERS;
    
    protected RecipeProvider(final HolderLookup.Provider registries, final RecipeOutput output) {
        this.registries = registries;
        this.items = (HolderGetter<Item>)registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ITEM);
        this.output = output;
    }
    
    protected abstract void buildRecipes();
    
    protected void generateForEnabledBlockFamilies(final FeatureFlagSet enabledFeatures) {
        BlockFamilies.getAllFamilies().filter(BlockFamily::shouldGenerateRecipe).forEach(blockFamily -> this.generateRecipes(blockFamily, enabledFeatures));
    }
    
    protected void oneToOneConversionRecipe(final ItemLike result, final ItemLike ingredient, final String group) {
        this.oneToOneConversionRecipe(result, ingredient, group, 1);
    }
    
    protected void oneToOneConversionRecipe(final ItemLike result, final ItemLike ingredient, final String group, final int resultCount) {
        this.shapeless(RecipeCategory.MISC, result, resultCount).requires(ingredient).group(group).unlockedBy(getHasName(ingredient), (Criterion<?>)this.has(ingredient)).save(this.output, getConversionRecipeName(result, ingredient));
    }
    
    protected void oreSmelting(final List<ItemLike> ingredients, final RecipeCategory category, final ItemLike result, final float experience, final int cookingTime, final String group) {
        this.oreCooking(RecipeSerializer.SMELTING_RECIPE, SmeltingRecipe::new, ingredients, category, result, experience, cookingTime, group, "_from_smelting");
    }
    
    protected void oreBlasting(final List<ItemLike> ingredients, final RecipeCategory category, final ItemLike result, final float experience, final int cookingTime, final String group) {
        this.oreCooking(RecipeSerializer.BLASTING_RECIPE, BlastingRecipe::new, ingredients, category, result, experience, cookingTime, group, "_from_blasting");
    }
    
    private <T extends AbstractCookingRecipe> void oreCooking(final RecipeSerializer<T> serializer, final AbstractCookingRecipe.Factory<T> recipeFactory, final List<ItemLike> ingredients, final RecipeCategory category, final ItemLike result, final float experience, final int cookingTime, final String group, final String suffix) {
        for (ItemLike itemLike : ingredients) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(itemLike), category, result, experience, cookingTime, serializer, recipeFactory).group(group).unlockedBy(getHasName(itemLike), (Criterion<?>)this.has(itemLike)).save(this.output, getItemName(result) + suffix + "_" + getItemName(itemLike));
        }
    }
    
    protected void netheriteSmithing(final Item ingredientItem, final RecipeCategory category, final Item resultItem) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(ingredientItem), this.tag(ItemTags.NETHERITE_TOOL_MATERIALS), category, resultItem).unlocks("has_netherite_ingot", this.has(ItemTags.NETHERITE_TOOL_MATERIALS)).save(this.output, getItemName(resultItem) + "_smithing");
    }
    
    protected void trimSmithing(final Item template, final ResourceKey<TrimPattern> pattern, final ResourceKey<Recipe<?>> recipe) {
        final Holder.Reference<TrimPattern> orThrow = this.registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.TRIM_PATTERN).getOrThrow(pattern);
        SmithingTrimRecipeBuilder.smithingTrim(Ingredient.of(template), this.tag(ItemTags.TRIMMABLE_ARMOR), this.tag(ItemTags.TRIM_MATERIALS), orThrow, RecipeCategory.MISC).unlocks("has_smithing_trim_template", this.has(template)).save(this.output, recipe);
    }
    
    protected void twoByTwoPacker(final RecipeCategory category, final ItemLike packed, final ItemLike unpacked) {
        this.shaped(category, packed, 1).define('#', unpacked).pattern("##").pattern("##").unlockedBy(getHasName(unpacked), (Criterion<?>)this.has(unpacked)).save(this.output);
    }
    
    protected void threeByThreePacker(final RecipeCategory category, final ItemLike packed, final ItemLike unpacked, final String criterionName) {
        this.shapeless(category, packed).requires(unpacked, 9).unlockedBy(criterionName, (Criterion<?>)this.has(unpacked)).save(this.output);
    }
    
    protected void threeByThreePacker(final RecipeCategory category, final ItemLike packed, final ItemLike unpacked) {
        this.threeByThreePacker(category, packed, unpacked, getHasName(unpacked));
    }
    
    protected void planksFromLog(final ItemLike planks, final TagKey<Item> logs, final int resultCount) {
        this.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, resultCount).requires(logs).group("planks").unlockedBy("has_log", (Criterion<?>)this.has(logs)).save(this.output);
    }
    
    protected void planksFromLogs(final ItemLike planks, final TagKey<Item> logs, final int result) {
        this.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, result).requires(logs).group("planks").unlockedBy("has_logs", (Criterion<?>)this.has(logs)).save(this.output);
    }
    
    protected void woodFromLogs(final ItemLike wood, final ItemLike log) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, wood, 3).define('#', log).pattern("##").pattern("##").group("bark").unlockedBy("has_log", (Criterion<?>)this.has(log)).save(this.output);
    }
    
    protected void woodenBoat(final ItemLike boat, final ItemLike material) {
        this.shaped(RecipeCategory.TRANSPORTATION, boat).define('#', material).pattern("# #").pattern("###").group("boat").unlockedBy("in_water", (Criterion<?>)insideOf(Blocks.WATER)).save(this.output);
    }
    
    protected void chestBoat(final ItemLike boat, final ItemLike material) {
        this.shapeless(RecipeCategory.TRANSPORTATION, boat).requires(Blocks.CHEST).requires(material).group("chest_boat").unlockedBy("has_boat", (Criterion<?>)this.has(ItemTags.BOATS)).save(this.output);
    }
    
    private RecipeBuilder buttonBuilder(final ItemLike button, final Ingredient material) {
        return this.shapeless(RecipeCategory.REDSTONE, button).requires(material);
    }
    
    protected RecipeBuilder doorBuilder(final ItemLike door, final Ingredient material) {
        return this.shaped(RecipeCategory.REDSTONE, door, 3).define('#', material).pattern("##").pattern("##").pattern("##");
    }
    
    private RecipeBuilder fenceBuilder(final ItemLike fence, final Ingredient material) {
        final int i = (fence == Blocks.NETHER_BRICK_FENCE) ? 6 : 3;
        final Item item = (fence == Blocks.NETHER_BRICK_FENCE) ? Items.NETHER_BRICK : Items.STICK;
        return this.shaped(RecipeCategory.DECORATIONS, fence, i).define('W', material).define('#', item).pattern("W#W").pattern("W#W");
    }
    
    private RecipeBuilder fenceGateBuilder(final ItemLike fenceGate, final Ingredient material) {
        return this.shaped(RecipeCategory.REDSTONE, fenceGate).define('#', Items.STICK).define('W', material).pattern("#W#").pattern("#W#");
    }
    
    protected void pressurePlate(final ItemLike pressurePlate, final ItemLike material) {
        this.pressurePlateBuilder(RecipeCategory.REDSTONE, pressurePlate, Ingredient.of(material)).unlockedBy(getHasName(material), this.has(material)).save(this.output);
    }
    
    private RecipeBuilder pressurePlateBuilder(final RecipeCategory category, final ItemLike pressurePlate, final Ingredient material) {
        return this.shaped(category, pressurePlate).define('#', material).pattern("##");
    }
    
    protected void slab(final RecipeCategory category, final ItemLike slab, final ItemLike material) {
        this.slabBuilder(category, slab, Ingredient.of(material)).unlockedBy(getHasName(material), this.has(material)).save(this.output);
    }
    
    protected void shelf(final ItemLike shelf, final ItemLike material) {
        this.shaped(RecipeCategory.DECORATIONS, shelf, 6).define('#', material).pattern("###").pattern("   ").pattern("###").group("shelf").unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output);
    }
    
    protected RecipeBuilder slabBuilder(final RecipeCategory category, final ItemLike slab, final Ingredient material) {
        return this.shaped(category, slab, 6).define('#', material).pattern("###");
    }
    
    protected RecipeBuilder stairBuilder(final ItemLike stairs, final Ingredient material) {
        return this.shaped(RecipeCategory.BUILDING_BLOCKS, stairs, 4).define('#', material).pattern("#  ").pattern("## ").pattern("###");
    }
    
    protected RecipeBuilder trapdoorBuilder(final ItemLike trapdoor, final Ingredient material) {
        return this.shaped(RecipeCategory.REDSTONE, trapdoor, 2).define('#', material).pattern("###").pattern("###");
    }
    
    private RecipeBuilder signBuilder(final ItemLike sign, final Ingredient material) {
        return this.shaped(RecipeCategory.DECORATIONS, sign, 3).group("sign").define('#', material).define('X', Items.STICK).pattern("###").pattern("###").pattern(" X ");
    }
    
    protected void hangingSign(final ItemLike sign, final ItemLike material) {
        this.shaped(RecipeCategory.DECORATIONS, sign, 6).group("hanging_sign").define('#', material).define('X', Items.IRON_CHAIN).pattern("X X").pattern("###").pattern("###").unlockedBy("has_stripped_logs", (Criterion<?>)this.has(material)).save(this.output);
    }
    
    protected void colorItemWithDye(final List<Item> dyeItems, final List<Item> dyeableItems, final String group, final RecipeCategory category) {
        this.colorWithDye(dyeItems, dyeableItems, null, group, category);
    }
    
    protected void colorWithDye(final List<Item> dyes, final List<Item> dyeableItems, final Item dye, final String group, final RecipeCategory category) {
        for (int i = 0; i < dyes.size(); ++i) {
            final Item item = dyes.get(i);
            final Item item2 = dyeableItems.get(i);
            Stream<Item> stream = dyeableItems.stream().filter(item2 -> !item2.equals(item1));
            if (dye != null) {
                stream = Stream.concat((Stream<? extends Item>)stream, (Stream<? extends Item>)Stream.of(dye));
            }
            this.shapeless(category, item2).requires(item).requires(Ingredient.of(stream)).group(group).unlockedBy("has_needed_dye", (Criterion<?>)this.has(item)).save(this.output, "dye_" + getItemName(item2));
        }
    }
    
    protected void carpet(final ItemLike carpet, final ItemLike material) {
        this.shaped(RecipeCategory.DECORATIONS, carpet, 3).define('#', material).pattern("##").group("carpet").unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output);
    }
    
    protected void bedFromPlanksAndWool(final ItemLike bed, final ItemLike wool) {
        this.shaped(RecipeCategory.DECORATIONS, bed).define('#', wool).define('X', ItemTags.PLANKS).pattern("###").pattern("XXX").group("bed").unlockedBy(getHasName(wool), (Criterion<?>)this.has(wool)).save(this.output);
    }
    
    protected void banner(final ItemLike banner, final ItemLike material) {
        this.shaped(RecipeCategory.DECORATIONS, banner).define('#', material).define('|', Items.STICK).pattern("###").pattern("###").pattern(" | ").group("banner").unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output);
    }
    
    protected void stainedGlassFromGlassAndDye(final ItemLike stainedGlass, final ItemLike dye) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, stainedGlass, 8).define('#', Blocks.GLASS).define('X', dye).pattern("###").pattern("#X#").pattern("###").group("stained_glass").unlockedBy("has_glass", (Criterion<?>)this.has(Blocks.GLASS)).save(this.output);
    }
    
    protected void dryGhast(final ItemLike dryGhast) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, dryGhast, 1).define('#', Items.GHAST_TEAR).define('X', Items.SOUL_SAND).pattern("###").pattern("#X#").pattern("###").group("dry_ghast").unlockedBy(getHasName(Items.GHAST_TEAR), (Criterion<?>)this.has(Items.GHAST_TEAR)).save(this.output);
    }
    
    protected void harness(final ItemLike harness, final ItemLike wool) {
        this.shaped(RecipeCategory.COMBAT, harness).define('#', wool).define('G', Items.GLASS).define('L', Items.LEATHER).pattern("LLL").pattern("G#G").group("harness").unlockedBy("has_dried_ghast", (Criterion<?>)this.has(Blocks.DRIED_GHAST)).save(this.output);
    }
    
    protected void stainedGlassPaneFromStainedGlass(final ItemLike stainedGlassPane, final ItemLike stainedGlass) {
        this.shaped(RecipeCategory.DECORATIONS, stainedGlassPane, 16).define('#', stainedGlass).pattern("###").pattern("###").group("stained_glass_pane").unlockedBy("has_glass", (Criterion<?>)this.has(stainedGlass)).save(this.output);
    }
    
    protected void stainedGlassPaneFromGlassPaneAndDye(final ItemLike stainedGlassPane, final ItemLike dye) {
        this.shaped(RecipeCategory.DECORATIONS, stainedGlassPane, 8).define('#', Blocks.GLASS_PANE).define('$', dye).pattern("###").pattern("#$#").pattern("###").group("stained_glass_pane").unlockedBy("has_glass_pane", (Criterion<?>)this.has(Blocks.GLASS_PANE)).unlockedBy(getHasName(dye), (Criterion<?>)this.has(dye)).save(this.output, getConversionRecipeName(stainedGlassPane, Blocks.GLASS_PANE));
    }
    
    protected void coloredTerracottaFromTerracottaAndDye(final ItemLike terracotta, final ItemLike dye) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, terracotta, 8).define('#', Blocks.TERRACOTTA).define('X', dye).pattern("###").pattern("#X#").pattern("###").group("stained_terracotta").unlockedBy("has_terracotta", (Criterion<?>)this.has(Blocks.TERRACOTTA)).save(this.output);
    }
    
    protected void concretePowder(final ItemLike concretePowder, final ItemLike dye) {
        this.shapeless(RecipeCategory.BUILDING_BLOCKS, concretePowder, 8).requires(dye).requires(Blocks.SAND, 4).requires(Blocks.GRAVEL, 4).group("concrete_powder").unlockedBy("has_sand", (Criterion<?>)this.has(Blocks.SAND)).unlockedBy("has_gravel", (Criterion<?>)this.has(Blocks.GRAVEL)).save(this.output);
    }
    
    protected void candle(final ItemLike candle, final ItemLike dye) {
        this.shapeless(RecipeCategory.DECORATIONS, candle).requires(Blocks.CANDLE).requires(dye).group("dyed_candle").unlockedBy(getHasName(dye), (Criterion<?>)this.has(dye)).save(this.output);
    }
    
    protected void wall(final RecipeCategory category, final ItemLike wall, final ItemLike material) {
        this.wallBuilder(category, wall, Ingredient.of(material)).unlockedBy(getHasName(material), this.has(material)).save(this.output);
    }
    
    private RecipeBuilder wallBuilder(final RecipeCategory category, final ItemLike wall, final Ingredient material) {
        return this.shaped(category, wall, 6).define('#', material).pattern("###").pattern("###");
    }
    
    protected void polished(final RecipeCategory category, final ItemLike result, final ItemLike material) {
        this.polishedBuilder(category, result, Ingredient.of(material)).unlockedBy(getHasName(material), this.has(material)).save(this.output);
    }
    
    private RecipeBuilder polishedBuilder(final RecipeCategory category, final ItemLike result, final Ingredient material) {
        return this.shaped(category, result, 4).define('S', material).pattern("SS").pattern("SS");
    }
    
    protected void cut(final RecipeCategory category, final ItemLike cutResult, final ItemLike material) {
        this.cutBuilder(category, cutResult, Ingredient.of(material)).unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output);
    }
    
    private ShapedRecipeBuilder cutBuilder(final RecipeCategory category, final ItemLike cutResult, final Ingredient material) {
        return this.shaped(category, cutResult, 4).define('#', material).pattern("##").pattern("##");
    }
    
    protected void chiseled(final RecipeCategory category, final ItemLike chiseledResult, final ItemLike material) {
        this.chiseledBuilder(category, chiseledResult, Ingredient.of(material)).unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output);
    }
    
    protected void mosaicBuilder(final RecipeCategory category, final ItemLike result, final ItemLike material) {
        this.shaped(category, result).define('#', material).pattern("#").pattern("#").unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output);
    }
    
    protected ShapedRecipeBuilder chiseledBuilder(final RecipeCategory category, final ItemLike chiseledResult, final Ingredient material) {
        return this.shaped(category, chiseledResult).define('#', material).pattern("#").pattern("#");
    }
    
    protected void stonecutterResultFromBase(final RecipeCategory category, final ItemLike result, final ItemLike material) {
        this.stonecutterResultFromBase(category, result, material, 1);
    }
    
    protected void stonecutterResultFromBase(final RecipeCategory category, final ItemLike result, final ItemLike material, final int resultCount) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(material), category, result, resultCount).unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output, getConversionRecipeName(result, material) + "_stonecutting");
    }
    
    private void smeltingResultFromBase(final ItemLike result, final ItemLike ingredient) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ingredient), RecipeCategory.BUILDING_BLOCKS, result, 0.1f, 200).unlockedBy(getHasName(ingredient), (Criterion<?>)this.has(ingredient)).save(this.output);
    }
    
    protected void nineBlockStorageRecipes(final RecipeCategory unpackedCategory, final ItemLike unpacked, final RecipeCategory packedCategory, final ItemLike packed) {
        this.nineBlockStorageRecipes(unpackedCategory, unpacked, packedCategory, packed, getSimpleRecipeName(packed), null, getSimpleRecipeName(unpacked), null);
    }
    
    protected void nineBlockStorageRecipesWithCustomPacking(final RecipeCategory unpackedCategory, final ItemLike unpacked, final RecipeCategory packedCategory, final ItemLike packed, final String packedName, final String packedGroup) {
        this.nineBlockStorageRecipes(unpackedCategory, unpacked, packedCategory, packed, packedName, packedGroup, getSimpleRecipeName(unpacked), null);
    }
    
    protected void nineBlockStorageRecipesRecipesWithCustomUnpacking(final RecipeCategory unpackedCategory, final ItemLike unpacked, final RecipeCategory packedCategory, final ItemLike packed, final String unpackedName, final String unpackedGroup) {
        this.nineBlockStorageRecipes(unpackedCategory, unpacked, packedCategory, packed, getSimpleRecipeName(packed), null, unpackedName, unpackedGroup);
    }
    
    private void nineBlockStorageRecipes(final RecipeCategory unpackedCategory, final ItemLike unpacked, final RecipeCategory packedCategory, final ItemLike packed, final String packedName, final String packedGroup, final String unpackedName, final String unpackedGroup) {
        this.shapeless(unpackedCategory, unpacked, 9).requires(packed).group(unpackedGroup).unlockedBy(getHasName(packed), (Criterion<?>)this.has(packed)).save(this.output, ResourceKey.create((ResourceKey<? extends Registry<Recipe<?>>>)Registries.RECIPE, Identifier.parse(unpackedName)));
        this.shaped(packedCategory, packed).define('#', unpacked).pattern("###").pattern("###").pattern("###").group(packedGroup).unlockedBy(getHasName(unpacked), (Criterion<?>)this.has(unpacked)).save(this.output, ResourceKey.create((ResourceKey<? extends Registry<Recipe<?>>>)Registries.RECIPE, Identifier.parse(packedName)));
    }
    
    protected void copySmithingTemplate(final ItemLike template, final ItemLike baseItem) {
        this.shaped(RecipeCategory.MISC, template, 2).define('#', Items.DIAMOND).define('C', baseItem).define('S', template).pattern("#S#").pattern("#C#").pattern("###").unlockedBy(getHasName(template), (Criterion<?>)this.has(template)).save(this.output);
    }
    
    protected void copySmithingTemplate(final ItemLike template, final Ingredient baseItem) {
        this.shaped(RecipeCategory.MISC, template, 2).define('#', Items.DIAMOND).define('C', baseItem).define('S', template).pattern("#S#").pattern("#C#").pattern("###").unlockedBy(getHasName(template), (Criterion<?>)this.has(template)).save(this.output);
    }
    
    protected <T extends AbstractCookingRecipe> void cookRecipes(final String cookingMethod, final RecipeSerializer<T> cookingSerializer, final AbstractCookingRecipe.Factory<T> recipeFactory, final int cookingTime) {
        this.simpleCookingRecipe(cookingMethod, cookingSerializer, recipeFactory, cookingTime, Items.BEEF, Items.COOKED_BEEF, 0.35f);
        this.simpleCookingRecipe(cookingMethod, cookingSerializer, recipeFactory, cookingTime, Items.CHICKEN, Items.COOKED_CHICKEN, 0.35f);
        this.simpleCookingRecipe(cookingMethod, cookingSerializer, recipeFactory, cookingTime, Items.COD, Items.COOKED_COD, 0.35f);
        this.simpleCookingRecipe(cookingMethod, cookingSerializer, recipeFactory, cookingTime, Items.KELP, Items.DRIED_KELP, 0.1f);
        this.simpleCookingRecipe(cookingMethod, cookingSerializer, recipeFactory, cookingTime, Items.SALMON, Items.COOKED_SALMON, 0.35f);
        this.simpleCookingRecipe(cookingMethod, cookingSerializer, recipeFactory, cookingTime, Items.MUTTON, Items.COOKED_MUTTON, 0.35f);
        this.simpleCookingRecipe(cookingMethod, cookingSerializer, recipeFactory, cookingTime, Items.PORKCHOP, Items.COOKED_PORKCHOP, 0.35f);
        this.simpleCookingRecipe(cookingMethod, cookingSerializer, recipeFactory, cookingTime, Items.POTATO, Items.BAKED_POTATO, 0.35f);
        this.simpleCookingRecipe(cookingMethod, cookingSerializer, recipeFactory, cookingTime, Items.RABBIT, Items.COOKED_RABBIT, 0.35f);
    }
    
    private <T extends AbstractCookingRecipe> void simpleCookingRecipe(final String cookingMethod, final RecipeSerializer<T> cookingSerializer, final AbstractCookingRecipe.Factory<T> recipeFactory, final int cookingTime, final ItemLike material, final ItemLike result, final float experience) {
        SimpleCookingRecipeBuilder.generic(Ingredient.of(material), RecipeCategory.FOOD, result, experience, cookingTime, cookingSerializer, recipeFactory).unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output, getItemName(result) + "_from_" + cookingMethod);
    }
    
    protected void waxRecipes(final FeatureFlagSet requiredFeatures) {
        HoneycombItem.WAXABLES.get().forEach((block, block1) -> {
            if (block1.requiredFeatures().isSubsetOf(requiredFeatures)) {
                final Pair<RecipeCategory, String> pair = HoneycombItem.WAXED_RECIPES.getOrDefault(block1, Pair.of(RecipeCategory.BUILDING_BLOCKS, getItemName(block1)));
                final RecipeCategory recipeCategory = pair.getFirst();
                final String string = pair.getSecond();
                this.shapeless(recipeCategory, block1).requires(block).requires(Items.HONEYCOMB).group(string).unlockedBy(getHasName(block), (Criterion<?>)this.has(block)).save(this.output, getConversionRecipeName(block1, Items.HONEYCOMB));
            }
        });
    }
    
    protected void grate(final Block grateBlock, final Block material) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, grateBlock, 4).define('M', material).pattern(" M ").pattern("M M").pattern(" M ").group(getItemName(grateBlock)).unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output);
    }
    
    protected void copperBulb(final Block bulbBlock, final Block material) {
        this.shaped(RecipeCategory.REDSTONE, bulbBlock, 4).define('C', material).define('R', Items.REDSTONE).define('B', Items.BLAZE_ROD).pattern(" C ").pattern("CBC").pattern(" R ").unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).group(getItemName(bulbBlock)).save(this.output);
    }
    
    protected void waxedChiseled(final Block result, final Block material) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, result).define('M', material).pattern(" M ").pattern(" M ").group(getItemName(result)).unlockedBy(getHasName(material), (Criterion<?>)this.has(material)).save(this.output);
    }
    
    protected void suspiciousStew(final Item flowerItem, final SuspiciousEffectHolder effect) {
        final ItemStack itemStack = new ItemStack(Items.SUSPICIOUS_STEW.builtInRegistryHolder(), 1, DataComponentPatch.builder().set(DataComponents.SUSPICIOUS_STEW_EFFECTS, effect.getSuspiciousEffects()).build());
        this.shapeless(RecipeCategory.FOOD, itemStack).requires(Items.BOWL).requires(Items.BROWN_MUSHROOM).requires(Items.RED_MUSHROOM).requires(flowerItem).group("suspicious_stew").unlockedBy(getHasName(flowerItem), (Criterion<?>)this.has(flowerItem)).save(this.output, getItemName(itemStack.getItem()) + "_from_" + getItemName(flowerItem));
    }
    
    protected void generateRecipes(final BlockFamily blockFamily, final FeatureFlagSet requiredFeatures) {
        blockFamily.getVariants().forEach((variant, block) -> {
            if (block.requiredFeatures().isSubsetOf(requiredFeatures)) {
                final FamilyRecipeProvider familyRecipeProvider = RecipeProvider.SHAPE_BUILDERS.get(variant);
                final ItemLike baseBlock = this.getBaseBlock(blockFamily, variant);
                if (familyRecipeProvider != null) {
                    final RecipeBuilder recipeBuilder = familyRecipeProvider.create(this, block, baseBlock);
                    blockFamily.getRecipeGroupPrefix().ifPresent(string -> recipeBuilder.group(string + ((variant == BlockFamily.Variant.CUT) ? "" : ("_" + variant.getRecipeGroup()))));
                    recipeBuilder.unlockedBy(blockFamily.getRecipeUnlockedBy().orElseGet(() -> getHasName(baseBlock)), this.has(baseBlock));
                    recipeBuilder.save(this.output);
                }
                if (variant == BlockFamily.Variant.CRACKED) {
                    this.smeltingResultFromBase(block, baseBlock);
                }
            }
        });
    }
    
    private Block getBaseBlock(final BlockFamily family, final BlockFamily.Variant variant) {
        if (variant != BlockFamily.Variant.CHISELED) {
            return family.getBaseBlock();
        }
        if (!family.getVariants().containsKey(BlockFamily.Variant.SLAB)) {
            throw new IllegalStateException("Slab is not defined for the family.");
        }
        return family.get(BlockFamily.Variant.SLAB);
    }
    
    private static Criterion<EnterBlockTrigger.TriggerInstance> insideOf(final Block block) {
        return CriteriaTriggers.ENTER_BLOCK.createCriterion(new EnterBlockTrigger.TriggerInstance(Optional.empty(), (Optional<Holder<Block>>)Optional.of(block.builtInRegistryHolder()), Optional.empty()));
    }
    
    private Criterion<InventoryChangeTrigger.TriggerInstance> has(final MinMaxBounds.Ints count, final ItemLike item) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(this.items, item).withCount(count));
    }
    
    protected Criterion<InventoryChangeTrigger.TriggerInstance> has(final ItemLike item) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(this.items, item));
    }
    
    protected Criterion<InventoryChangeTrigger.TriggerInstance> has(final TagKey<Item> tag) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(this.items, tag));
    }
    
    private static Criterion<InventoryChangeTrigger.TriggerInstance> inventoryTrigger(final ItemPredicate.Builder... items) {
        return inventoryTrigger((ItemPredicate[])Arrays.stream(items).map((Function<? super ItemPredicate.Builder, ?>)ItemPredicate.Builder::build).toArray(ItemPredicate[]::new));
    }
    
    private static Criterion<InventoryChangeTrigger.TriggerInstance> inventoryTrigger(final ItemPredicate... predicates) {
        return CriteriaTriggers.INVENTORY_CHANGED.createCriterion(new InventoryChangeTrigger.TriggerInstance(Optional.empty(), InventoryChangeTrigger.TriggerInstance.Slots.ANY, List.of(predicates)));
    }
    
    protected static String getHasName(final ItemLike item) {
        return "has_" + getItemName(item);
    }
    
    protected static String getItemName(final ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
    }
    
    protected static String getSimpleRecipeName(final ItemLike item) {
        return getItemName(item);
    }
    
    protected static String getConversionRecipeName(final ItemLike result, final ItemLike ingredient) {
        return getItemName(result) + "_from_" + getItemName(ingredient);
    }
    
    protected static String getSmeltingRecipeName(final ItemLike item) {
        return getItemName(item) + "_from_smelting";
    }
    
    protected static String getBlastingRecipeName(final ItemLike item) {
        return getItemName(item) + "_from_blasting";
    }
    
    protected Ingredient tag(final TagKey<Item> tag) {
        return Ingredient.of(this.items.getOrThrow(tag));
    }
    
    protected ShapedRecipeBuilder shaped(final RecipeCategory category, final ItemLike result) {
        return ShapedRecipeBuilder.shaped(this.items, category, result);
    }
    
    protected ShapedRecipeBuilder shaped(final RecipeCategory category, final ItemLike result, final int count) {
        return ShapedRecipeBuilder.shaped(this.items, category, result, count);
    }
    
    protected ShapelessRecipeBuilder shapeless(final RecipeCategory category, final ItemStack result) {
        return ShapelessRecipeBuilder.shapeless(this.items, category, result);
    }
    
    protected ShapelessRecipeBuilder shapeless(final RecipeCategory category, final ItemLike result) {
        return ShapelessRecipeBuilder.shapeless(this.items, category, result);
    }
    
    protected ShapelessRecipeBuilder shapeless(final RecipeCategory category, final ItemLike result, final int count) {
        return ShapelessRecipeBuilder.shapeless(this.items, category, result, count);
    }
    
    static {
        SHAPE_BUILDERS = ImmutableMap.builder().put(BlockFamily.Variant.BUTTON, (recipeProvider, ingredient, result) -> recipeProvider.buttonBuilder(ingredient, Ingredient.of(result))).put(BlockFamily.Variant.CHISELED, (recipeProvider, ingredient, result) -> recipeProvider.chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, ingredient, Ingredient.of(result))).put(BlockFamily.Variant.CUT, (recipeProvider, ingredient, result) -> recipeProvider.cutBuilder(RecipeCategory.BUILDING_BLOCKS, ingredient, Ingredient.of(result))).put(BlockFamily.Variant.DOOR, (recipeProvider, ingredient, result) -> recipeProvider.doorBuilder(ingredient, Ingredient.of(result))).put(BlockFamily.Variant.CUSTOM_FENCE, (recipeProvider, ingredient, result) -> recipeProvider.fenceBuilder(ingredient, Ingredient.of(result))).put(BlockFamily.Variant.FENCE, (recipeProvider, ingredient, result) -> recipeProvider.fenceBuilder(ingredient, Ingredient.of(result))).put(BlockFamily.Variant.CUSTOM_FENCE_GATE, (recipeProvider, ingredient, result) -> recipeProvider.fenceGateBuilder(ingredient, Ingredient.of(result))).put(BlockFamily.Variant.FENCE_GATE, (recipeProvider, ingredient, result) -> recipeProvider.fenceGateBuilder(ingredient, Ingredient.of(result))).put(BlockFamily.Variant.SIGN, (recipeProvider, ingredient, result) -> recipeProvider.signBuilder(ingredient, Ingredient.of(result))).put(BlockFamily.Variant.SLAB, (recipeProvider, ingredient, result) -> recipeProvider.slabBuilder(RecipeCategory.BUILDING_BLOCKS, ingredient, Ingredient.of(result))).put(BlockFamily.Variant.STAIRS, (recipeProvider, ingredient, result) -> recipeProvider.stairBuilder(ingredient, Ingredient.of(result))).put(BlockFamily.Variant.PRESSURE_PLATE, (recipeProvider, ingredient, result) -> recipeProvider.pressurePlateBuilder(RecipeCategory.REDSTONE, ingredient, Ingredient.of(result))).put(BlockFamily.Variant.POLISHED, (recipeProvider, ingredient, result) -> recipeProvider.polishedBuilder(RecipeCategory.BUILDING_BLOCKS, ingredient, Ingredient.of(result))).put(BlockFamily.Variant.TRAPDOOR, (recipeProvider, ingredient, result) -> recipeProvider.trapdoorBuilder(ingredient, Ingredient.of(result))).put(BlockFamily.Variant.WALL, (recipeProvider, ingredient, result) -> recipeProvider.wallBuilder(RecipeCategory.DECORATIONS, ingredient, Ingredient.of(result))).build();
    }
    
    protected abstract static class Runner implements DataProvider
    {
        private final PackOutput packOutput;
        private final CompletableFuture<HolderLookup.Provider> registries;
        
        protected Runner(final PackOutput packOutput, final CompletableFuture<HolderLookup.Provider> registries) {
            this.packOutput = packOutput;
            this.registries = registries;
        }
        
        @Override
        public final CompletableFuture<?> run(final CachedOutput output) {
            return this.registries.thenCompose(provider -> {
                final PackOutput.PathProvider pathProvider = this.packOutput.createRegistryElementsPathProvider(Registries.RECIPE);
                final PackOutput.PathProvider pathProvider2 = this.packOutput.createRegistryElementsPathProvider(Registries.ADVANCEMENT);
                final HashSet<Object> set = Sets.newHashSet();
                final ArrayList list = new ArrayList();
                final RecipeOutput recipeOutput = new RecipeOutput(this) {
                    final /* synthetic */ Set val$set;
                    final /* synthetic */ List val$list;
                    final /* synthetic */ CachedOutput val$output;
                    final /* synthetic */ HolderLookup.Provider val$provider;
                    final /* synthetic */ PackOutput.PathProvider val$pathProvider;
                    final /* synthetic */ PackOutput.PathProvider val$pathProvider1;
                    
                    @Override
                    public void accept(final ResourceKey<Recipe<?>> key, final Recipe<?> recipe, final AdvancementHolder advancement) {
                        if (!this.val$set.add(key)) {
                            throw new IllegalStateException("Duplicate recipe " + String.valueOf(key.identifier()));
                        }
                        this.saveRecipe(key, recipe);
                        if (advancement != null) {
                            this.saveAdvancement(advancement);
                        }
                    }
                    
                    @Override
                    public Advancement.Builder advancement() {
                        return Advancement.Builder.recipeAdvancement().parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
                    }
                    
                    @Override
                    public void includeRootAdvancement() {
                        final AdvancementHolder advancementHolder = Advancement.Builder.recipeAdvancement().addCriterion("impossible", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance())).build(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
                        this.saveAdvancement(advancementHolder);
                    }
                    
                    private void saveRecipe(final ResourceKey<Recipe<?>> id, final Recipe<?> recipe) {
                        this.val$list.add(DataProvider.saveStable(this.val$output, this.val$provider, Recipe.CODEC, recipe, this.val$pathProvider.json(id.identifier())));
                    }
                    
                    private void saveAdvancement(final AdvancementHolder advancement) {
                        this.val$list.add(DataProvider.saveStable(this.val$output, this.val$provider, Advancement.CODEC, advancement.value(), this.val$pathProvider1.json(advancement.id())));
                    }
                };
                this.createRecipeProvider(provider, recipeOutput).buildRecipes();
                return CompletableFuture.allOf((CompletableFuture<?>[])list.toArray(CompletableFuture[]::new));
            });
        }
        
        protected abstract RecipeProvider createRecipeProvider(final HolderLookup.Provider p0, final RecipeOutput p1);
    }
    
    @FunctionalInterface
    interface FamilyRecipeProvider
    {
        RecipeBuilder create(final RecipeProvider p0, final ItemLike p1, final ItemLike p2);
    }
}
