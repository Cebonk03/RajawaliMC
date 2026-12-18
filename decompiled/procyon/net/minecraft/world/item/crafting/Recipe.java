// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.Level;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.Codec;

public interface Recipe<T extends RecipeInput>
{
    public static final Codec<Recipe<?>> CODEC = BuiltInRegistries.RECIPE_SERIALIZER.byNameCodec().dispatch((Function<? super Recipe<?>, ? extends RecipeSerializer<?>>)Recipe::getSerializer, (Function<? super RecipeSerializer<?>, ? extends MapCodec<? extends Recipe<?>>>)RecipeSerializer::codec);
    public static final Codec<ResourceKey<Recipe<?>>> KEY_CODEC = ResourceKey.codec((ResourceKey<? extends Registry<Recipe<?>>>)Registries.RECIPE);
    public static final StreamCodec<RegistryFriendlyByteBuf, Recipe<?>> STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.RECIPE_SERIALIZER).dispatch((Function<? super Recipe<?>, ?>)Recipe::getSerializer, (Function<? super Object, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends Recipe<?>>>)RecipeSerializer::streamCodec);
    
    boolean matches(final T p0, final Level p1);
    
    ItemStack assemble(final T p0, final HolderLookup.Provider p1);
    
    default boolean isSpecial() {
        return false;
    }
    
    default boolean showNotification() {
        return true;
    }
    
    default String group() {
        return "";
    }
    
    RecipeSerializer<? extends Recipe<T>> getSerializer();
    
    RecipeType<? extends Recipe<T>> getType();
    
    PlacementInfo placementInfo();
    
    default List<RecipeDisplay> display() {
        return List.of();
    }
    
    RecipeBookCategory recipeBookCategory();
    
    org.bukkit.inventory.Recipe toBukkitRecipe(final NamespacedKey p0);
}
