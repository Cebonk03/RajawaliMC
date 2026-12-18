// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Collection;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import java.util.Set;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class RecipePropertySet
{
    public static final ResourceKey<? extends Registry<RecipePropertySet>> TYPE_KEY;
    public static final ResourceKey<RecipePropertySet> SMITHING_BASE;
    public static final ResourceKey<RecipePropertySet> SMITHING_TEMPLATE;
    public static final ResourceKey<RecipePropertySet> SMITHING_ADDITION;
    public static final ResourceKey<RecipePropertySet> FURNACE_INPUT;
    public static final ResourceKey<RecipePropertySet> BLAST_FURNACE_INPUT;
    public static final ResourceKey<RecipePropertySet> SMOKER_INPUT;
    public static final ResourceKey<RecipePropertySet> CAMPFIRE_INPUT;
    public static final StreamCodec<RegistryFriendlyByteBuf, RecipePropertySet> STREAM_CODEC;
    public static final RecipePropertySet EMPTY;
    private final Set<Holder<Item>> items;
    
    private RecipePropertySet(final Set<Holder<Item>> items) {
        this.items = items;
    }
    
    private static ResourceKey<RecipePropertySet> registerVanilla(final String name) {
        return ResourceKey.create(RecipePropertySet.TYPE_KEY, Identifier.withDefaultNamespace(name));
    }
    
    public boolean test(final ItemStack stack) {
        return this.items.contains(stack.getItemHolder());
    }
    
    static RecipePropertySet create(final Collection<Ingredient> ingredients) {
        final Set<Holder<Item>> set = ingredients.stream().flatMap((Function<? super Ingredient, ? extends Stream<?>>)Ingredient::items).collect((Collector<? super Object, ?, Set<Holder<Item>>>)Collectors.toUnmodifiableSet());
        return new RecipePropertySet(set);
    }
    
    static {
        TYPE_KEY = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("recipe_property_set"));
        SMITHING_BASE = registerVanilla("smithing_base");
        SMITHING_TEMPLATE = registerVanilla("smithing_template");
        SMITHING_ADDITION = registerVanilla("smithing_addition");
        FURNACE_INPUT = registerVanilla("furnace_input");
        BLAST_FURNACE_INPUT = registerVanilla("blast_furnace_input");
        SMOKER_INPUT = registerVanilla("smoker_input");
        CAMPFIRE_INPUT = registerVanilla("campfire_input");
        STREAM_CODEC = Item.STREAM_CODEC.apply(ByteBufCodecs.list()).map(list -> new RecipePropertySet(Set.copyOf((Collection<? extends Holder<Item>>)list)), recipePropertySet -> List.copyOf((Collection<?>)recipePropertySet.items));
        EMPTY = new RecipePropertySet(Set.of());
    }
}
