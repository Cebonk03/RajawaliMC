// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import java.util.Objects;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Holder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import java.util.OptionalInt;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.server.level.ServerLevel;
import java.util.Collections;
import com.google.common.annotations.VisibleForTesting;
import com.google.gson.JsonParseException;
import com.google.gson.JsonObject;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import java.util.function.Consumer;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.IdentityHashMap;
import java.util.stream.Collectors;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import org.spigotmc.AsyncCatcher;
import java.util.SortedMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import java.util.ArrayList;
import com.google.gson.JsonElement;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.Identifier;
import java.util.TreeMap;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.flag.FeatureFlagSet;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import org.slf4j.Logger;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;

public class RecipeManager extends SimplePreparableReloadListener<RecipeMap> implements RecipeAccess
{
    private static final Logger LOGGER;
    private static final Map<ResourceKey<RecipePropertySet>, IngredientExtractor> RECIPE_PROPERTY_SETS;
    private static final FileToIdConverter RECIPE_LISTER;
    private final HolderLookup.Provider registries;
    public RecipeMap recipes;
    private Map<ResourceKey<RecipePropertySet>, RecipePropertySet> propertySets;
    private SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes;
    private List<ServerDisplayInfo> allDisplays;
    private Map<ResourceKey<Recipe<?>>, List<ServerDisplayInfo>> recipeToDisplay;
    private FeatureFlagSet featureflagset;
    
    public RecipeManager(final HolderLookup.Provider registries) {
        this.recipes = RecipeMap.EMPTY;
        this.propertySets = Map.of();
        this.stonecutterRecipes = SelectableRecipe.SingleInputSet.empty();
        this.allDisplays = List.of();
        this.recipeToDisplay = Map.of();
        this.registries = registries;
    }
    
    @Override
    protected RecipeMap prepare(final ResourceManager resourceManager, final ProfilerFiller profiler) {
        final SortedMap<Identifier, Recipe<?>> map = new TreeMap<Identifier, Recipe<?>>();
        SimpleJsonResourceReloadListener.scanDirectory(resourceManager, RecipeManager.RECIPE_LISTER, (DynamicOps<JsonElement>)this.registries.createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE), Recipe.CODEC, map);
        final List<RecipeHolder<?>> list = new ArrayList<RecipeHolder<?>>(map.size());
        map.forEach((location, recipe) -> {
            final ResourceKey<Recipe<?>> resourceKey = ResourceKey.create((ResourceKey<? extends Registry<Recipe<?>>>)Registries.RECIPE, location);
            final RecipeHolder<?> recipeHolder = new RecipeHolder<Object>(resourceKey, recipe);
            list.add(recipeHolder);
            return;
        });
        return RecipeMap.create(list);
    }
    
    @Override
    protected void apply(final RecipeMap object, final ResourceManager resourceManager, final ProfilerFiller profiler) {
        this.recipes = object;
        RecipeManager.LOGGER.info("Loaded {} recipes", (Object)object.values().size());
    }
    
    public void addRecipe(final RecipeHolder<?> holder) {
        AsyncCatcher.catchOp("Recipe Add");
        this.recipes.addRecipe(holder);
        this.finalizeRecipeLoading();
    }
    
    public void finalizeRecipeLoading() {
        if (this.featureflagset != null) {
            this.finalizeRecipeLoading(this.featureflagset);
            MinecraftServer.getServer().getPlayerList().reloadResources();
        }
    }
    
    public void finalizeRecipeLoading(final FeatureFlagSet enabledFeatures) {
        this.featureflagset = enabledFeatures;
        final List<SelectableRecipe.SingleInputEntry<StonecutterRecipe>> list = new ArrayList<SelectableRecipe.SingleInputEntry<StonecutterRecipe>>();
        final List<IngredientCollector> list2 = RecipeManager.RECIPE_PROPERTY_SETS.entrySet().stream().map(entry -> new IngredientCollector(entry.getKey(), entry.getValue())).toList();
        this.recipes.values().forEach(recipe -> {
            final Recipe<?> recipe2 = recipe.value();
            if (!recipe2.isSpecial() && recipe2.placementInfo().isImpossibleToPlace()) {
                RecipeManager.LOGGER.warn("Recipe {} can't be placed due to empty ingredients and will be ignored", recipe.id().identifier());
            }
            else {
                list1.forEach(collector -> collector.accept((Recipe<?>)recipe1));
                if (recipe2 instanceof final StonecutterRecipe stonecutterRecipe) {
                    if (isIngredientEnabled(enabledFeatures, stonecutterRecipe.input()) && stonecutterRecipe.resultDisplay().isEnabled(enabledFeatures)) {
                        new SelectableRecipe.SingleInputEntry(stonecutterRecipe.input(), new SelectableRecipe(stonecutterRecipe.resultDisplay(), Optional.of(recipe)));
                        final SelectableRecipe.SingleInputEntry singleInputEntry;
                        list.add(singleInputEntry);
                    }
                }
            }
            return;
        });
        this.propertySets = list2.stream().collect(Collectors.toUnmodifiableMap(collector -> collector.key, collector -> collector.asPropertySet(enabledFeatures)));
        this.stonecutterRecipes = new SelectableRecipe.SingleInputSet<StonecutterRecipe>(list);
        this.allDisplays = unpackRecipeInfo(this.recipes.values(), enabledFeatures);
        this.recipeToDisplay = this.allDisplays.stream().collect((Collector<? super Object, ?, Map<ResourceKey<Recipe<?>>, List<ServerDisplayInfo>>>)Collectors.groupingBy(displayInfo -> displayInfo.parent.id(), (Supplier<R>)IdentityHashMap::new, (Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
    }
    
    static List<Ingredient> filterDisabled(final FeatureFlagSet enabledFeatures, final List<Ingredient> ingredients) {
        ingredients.removeIf(ingredient -> !isIngredientEnabled(enabledFeatures, ingredient));
        return ingredients;
    }
    
    private static boolean isIngredientEnabled(final FeatureFlagSet enabledFeatures, final Ingredient ingredient) {
        return ingredient.items().allMatch(item -> item.value().isEnabled(enabledFeatures));
    }
    
    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(final RecipeType<T> recipeType, final I input, final Level level, final ResourceKey<Recipe<?>> recipe) {
        final RecipeHolder<T> recipeHolder = (recipe != null) ? this.byKeyTyped(recipeType, recipe) : null;
        return this.getRecipeFor(recipeType, input, level, recipeHolder);
    }
    
    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(final RecipeType<T> recipeType, final I input, final Level level, final RecipeHolder<T> lastRecipe) {
        return (lastRecipe != null && lastRecipe.value().matches(input, level)) ? Optional.of(lastRecipe) : this.getRecipeFor(recipeType, input, level);
    }
    
    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(final RecipeType<T> recipeType, final I input, final Level level) {
        if (input.isEmpty()) {
            return Optional.empty();
        }
        RecipeHolder<T> lastRecipe = null;
        for (final RecipeHolder<T> recipeHolder : this.recipes.byType(recipeType)) {
            if (recipeHolder.value().matches(input, level)) {
                lastRecipe = recipeHolder;
            }
        }
        return (lastRecipe != null) ? Optional.of(lastRecipe) : Optional.empty();
    }
    
    public Optional<RecipeHolder<?>> byKey(final ResourceKey<Recipe<?>> key) {
        return Optional.ofNullable(this.recipes.byKey(key));
    }
    
    private <T extends Recipe<?>> RecipeHolder<T> byKeyTyped(final RecipeType<T> type, final ResourceKey<Recipe<?>> key) {
        final RecipeHolder<?> recipeHolder = this.recipes.byKey(key);
        return (RecipeHolder<T>)((recipeHolder != null && ((Recipe<RecipeInput>)recipeHolder.value()).getType().equals(type)) ? recipeHolder : null);
    }
    
    public Map<ResourceKey<RecipePropertySet>, RecipePropertySet> getSynchronizedItemProperties() {
        return this.propertySets;
    }
    
    public SelectableRecipe.SingleInputSet<StonecutterRecipe> getSynchronizedStonecutterRecipes() {
        return this.stonecutterRecipes;
    }
    
    @Override
    public RecipePropertySet propertySet(final ResourceKey<RecipePropertySet> propertySet) {
        return this.propertySets.getOrDefault(propertySet, RecipePropertySet.EMPTY);
    }
    
    @Override
    public SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes() {
        return this.stonecutterRecipes;
    }
    
    public Collection<RecipeHolder<?>> getRecipes() {
        return this.recipes.values();
    }
    
    public ServerDisplayInfo getRecipeFromDisplay(final RecipeDisplayId display) {
        final int index = display.index();
        return (index >= 0 && index < this.allDisplays.size()) ? this.allDisplays.get(index) : null;
    }
    
    public void listDisplaysForRecipe(final ResourceKey<Recipe<?>> recipe, final Consumer<RecipeDisplayEntry> output) {
        final List<ServerDisplayInfo> list = this.recipeToDisplay.get(recipe);
        if (list != null) {
            list.forEach(displayInfo -> output.accept(displayInfo.display));
        }
    }
    
    @VisibleForTesting
    protected static RecipeHolder<?> fromJson(final ResourceKey<Recipe<?>> recipe, final JsonObject json, final HolderLookup.Provider registries) {
        final Recipe<?> recipe2 = Recipe.CODEC.parse(registries.createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE), json).getOrThrow(JsonParseException::new);
        return new RecipeHolder<Object>(recipe, recipe2);
    }
    
    public boolean removeRecipe(final ResourceKey<Recipe<?>> mcKey) {
        final boolean removed = this.recipes.removeRecipe(mcKey);
        if (removed) {
            this.finalizeRecipeLoading();
        }
        return removed;
    }
    
    public void clearRecipes() {
        this.recipes = RecipeMap.create((Iterable<RecipeHolder<?>>)Collections.emptyList());
        this.finalizeRecipeLoading();
    }
    
    public static <I extends RecipeInput, T extends Recipe<I>> CachedCheck<I, T> createCheck(final RecipeType<T> recipeType) {
        return new CachedCheck<I, T>() {
            private ResourceKey<Recipe<?>> lastRecipe;
            
            @Override
            public Optional<RecipeHolder<T>> getRecipeFor(final I input, final ServerLevel level) {
                final RecipeManager recipeManager = level.recipeAccess();
                final Optional<RecipeHolder<T>> recipeFor = recipeManager.getRecipeFor(recipeType, input, level, this.lastRecipe);
                if (recipeFor.isPresent()) {
                    final RecipeHolder<T> recipeHolder = recipeFor.get();
                    this.lastRecipe = recipeHolder.id();
                    return Optional.of(recipeHolder);
                }
                return Optional.empty();
            }
        };
    }
    
    private static List<ServerDisplayInfo> unpackRecipeInfo(final Iterable<RecipeHolder<?>> recipes, final FeatureFlagSet enabledFeatures) {
        final List<ServerDisplayInfo> list = new ArrayList<ServerDisplayInfo>();
        final Object2IntMap<String> map = new Object2IntOpenHashMap<String>();
        for (final RecipeHolder<?> recipeHolder : recipes) {
            final Recipe<?> recipe = (Recipe<?>)recipeHolder.value();
            OptionalInt optionalInt;
            if (recipe.group().isEmpty()) {
                optionalInt = OptionalInt.empty();
            }
            else {
                optionalInt = OptionalInt.of(map.computeIfAbsent(recipe.group(), object -> map.size()));
            }
            Optional<List<Ingredient>> optional;
            if (recipe.isSpecial()) {
                optional = Optional.empty();
            }
            else {
                optional = Optional.of(recipe.placementInfo().ingredients());
            }
            for (final RecipeDisplay recipeDisplay : recipe.display()) {
                if (recipeDisplay.isEnabled(enabledFeatures)) {
                    final int size = list.size();
                    final RecipeDisplayId recipeDisplayId = new RecipeDisplayId(size);
                    final RecipeDisplayEntry recipeDisplayEntry = new RecipeDisplayEntry(recipeDisplayId, recipeDisplay, optionalInt, recipe.recipeBookCategory(), optional);
                    list.add(new ServerDisplayInfo(recipeDisplayEntry, recipeHolder));
                }
            }
        }
        return list;
    }
    
    private static IngredientExtractor forSingleInput(final RecipeType<? extends SingleItemRecipe> recipeType) {
        return recipe -> {
            Optional<Ingredient> optional;
            if (recipe.getType() == recipeType && recipe instanceof SingleItemRecipe) {
                final SingleItemRecipe singleItemRecipe = (SingleItemRecipe)recipe;
                optional = Optional.of(singleItemRecipe.input());
            }
            else {
                optional = Optional.empty();
            }
            return optional;
        };
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        RECIPE_PROPERTY_SETS = Map.of(RecipePropertySet.SMITHING_ADDITION, recipe -> {
            Optional<Ingredient> optional;
            if (recipe instanceof final SmithingRecipe smithingRecipe) {
                optional = smithingRecipe.additionIngredient();
            }
            else {
                optional = Optional.empty();
            }
            return optional;
        }, RecipePropertySet.SMITHING_BASE, recipe -> {
            Optional<Ingredient> optional2;
            if (recipe instanceof final SmithingRecipe smithingRecipe2) {
                optional2 = Optional.of(smithingRecipe2.baseIngredient());
            }
            else {
                optional2 = Optional.empty();
            }
            return optional2;
        }, RecipePropertySet.SMITHING_TEMPLATE, recipe -> {
            Optional<Ingredient> optional3;
            if (recipe instanceof final SmithingRecipe smithingRecipe3) {
                optional3 = smithingRecipe3.templateIngredient();
            }
            else {
                optional3 = Optional.empty();
            }
            return optional3;
        }, RecipePropertySet.FURNACE_INPUT, forSingleInput(RecipeType.SMELTING), RecipePropertySet.BLAST_FURNACE_INPUT, forSingleInput(RecipeType.BLASTING), RecipePropertySet.SMOKER_INPUT, forSingleInput(RecipeType.SMOKING), RecipePropertySet.CAMPFIRE_INPUT, forSingleInput(RecipeType.CAMPFIRE_COOKING));
        RECIPE_LISTER = FileToIdConverter.registry(Registries.RECIPE);
    }
    
    public static class IngredientCollector implements Consumer<Recipe<?>>
    {
        final ResourceKey<RecipePropertySet> key;
        private final IngredientExtractor extractor;
        private final List<Ingredient> ingredients;
        
        protected IngredientCollector(final ResourceKey<RecipePropertySet> key, final IngredientExtractor extractor) {
            this.ingredients = new ArrayList<Ingredient>();
            this.key = key;
            this.extractor = extractor;
        }
        
        @Override
        public void accept(final Recipe<?> recipe) {
            final Optional<Ingredient> apply = this.extractor.apply(recipe);
            final List<Ingredient> ingredients = this.ingredients;
            Objects.requireNonNull(ingredients);
            apply.ifPresent(ingredients::add);
        }
        
        public RecipePropertySet asPropertySet(final FeatureFlagSet enabledFeatures) {
            return RecipePropertySet.create(RecipeManager.filterDisabled(enabledFeatures, this.ingredients));
        }
    }
    
    record ServerDisplayInfo(RecipeDisplayEntry display, RecipeHolder<?> parent) {}
    
    @FunctionalInterface
    public interface IngredientExtractor
    {
        Optional<Ingredient> apply(final Recipe<?> p0);
    }
    
    public interface CachedCheck<I extends RecipeInput, T extends Recipe<I>>
    {
        Optional<RecipeHolder<T>> getRecipeFor(final I p0, final ServerLevel p1);
    }
}
